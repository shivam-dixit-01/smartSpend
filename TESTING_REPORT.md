# TESTING_REPORT.md — SmartSpend Final Verification

**Environment:** Windows 11, JDK 26.0.2.1 (`--release 17`), Maven 3.10.2, Apache Tomcat 10.1.62 (`http://localhost:8080/SmartSpend/`), MySQL 8.0.40 (`smartspend` DB).  
**Last Verified:** 2026-12-08 (after fresh `mvn clean package` and fresh Tomcat 10.1.62 restart).

---

## A. Authentication & Session Security
| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| New user registration (`POST /register`) | Creates user with BCrypt hash (`$2a$`), redirects to `login.jsp?registered=1` | Redirected to `login.jsp?registered=1` | **Passed** |
| Duplicate email registration | Rejected without exposing SQL error | `"An account with this email already exists."` | **Passed** |
| Incorrect password login | Generic error, no session created | `"Invalid email or password."` | **Passed** |
| Valid login (`POST /login`) | Session created, `index.jsp` shows user name | Redirected to dashboard displaying user name | **Passed** |
| Unauthenticated access (`/`, `/dashboard`, `/income`, `/expenses`, `/transactions`) | `302` redirect to `login.jsp` with `no-store` cache headers | `302 -> /SmartSpend/login.jsp` | **Passed** |
| Unauthenticated API access (`/api/analytics`, `/api/insights`) | `401` JSON error | `401` JSON returned | **Passed** |
| Logout (`POST /logout`) & post-logout access | Invalidates session, subsequent protected calls redirect/`401` | Redirected to `login.jsp?loggedOut=1` | **Passed** |

## B. Transaction CRUD & Filtering
| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| Add Income (`POST /income`) | Validates positive amount/source/date, inserts `INCOME` for session user | Saved to MySQL, appears in list | **Passed** |
| Add Expense (`POST /expenses`) | Validates positive amount/category/date, inserts `EXPENSE` | Saved to MySQL, appears in list | **Passed** |
| Invalid CSRF / negative amount | Rejected (`403` / validation error) | `403` on bad CSRF; error message on negative amount | **Passed** |
| Edit Income & Expense (`POST /transactions/edit`) | Updates owned record & recalculates totals | Updated `"Salary Revised"` & `"Groceries Revised"` | **Passed** |
| Delete Transaction (`POST /transactions/delete`) | Removes owned record via POST + CSRF | Record removed from DB & UI | **Passed** |
| Search, Category, Type & Date filters (`GET /transactions`) | Returns matching user records only | All 4 filter modes returned exact matches | **Passed** |
| Persistence across logout & re-login | Saved records & totals remain | Balance `₹13,500.00` persisted after re-login | **Passed** |

## C. Multi-User Isolation (User A vs User B)
| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| User B views `/transactions` & `/api/analytics` | Sees `0` totals & no User A records | `0` totals, empty state | **Passed** |
| User B attempts `GET/POST /transactions/edit` on User A ID | Blocked (`error=notfound`) | Redirected with `error=notfound` | **Passed** |
| User B attempts `POST /transactions/delete` on User A ID | Blocked (`error=notfound`), User A data untouched | Redirected with `error=notfound` | **Passed** |

## D. Analytics & Charts
| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| `BigDecimal` totals (`this_month` / `last_month` / `last_6_months`) | Matches MySQL `SUM()` (`16,000` - `2,500` = `13,500`) | Exact match (`16000`, `2500`, `13500`) | **Passed** |
| Category breakdown (`EXPENSE` only) | Excludes `INCOME` categories | Returned `{"Food": 2500.0}` only | **Passed** |
| Monthly trend (6 chronological months) | Zero-fills empty months | 6 chronological labels returned | **Passed** |
| Invalid / reversed custom date range | `400 Bad Request` JSON | `400` returned | **Passed** |
| Empty user database state | `0` totals, empty category map, 6 zero months | Exact zero state returned | **Passed** |

## E. Gemini AI Insights
| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| Missing `GEMINI_API_KEY` fallback (`POST /api/insights`) | Safe `configured: false` JSON message; rest of app works | Clean fallback message returned | **Passed** |
| CSRF validation on `/api/insights` | `403` JSON for missing/invalid CSRF | `403` returned | **Passed** |
| Valid `GEMINI_API_KEY` live generation | Real Gemini summary returned | **Not Tested** (`GEMINI_API_KEY` not set) | **Not Tested** |
| Invalid `GEMINI_API_KEY` / timeout / rate limit | Graceful fallback message | **Not Tested** (no key configured; error paths implemented in `GeminiInsightsService`) | **Not Tested** |

## F. Build, Deployment & Assets
| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| `mvn clean package` | Clean WAR build (`target/SmartSpend.war`) | `BUILD SUCCESS` (23 Java files) | **Passed** |
| Fresh Tomcat 10.1.62 restart & deploy | Startup without errors, app reachable | Started in `2494 ms`, `http://localhost:8080/SmartSpend/` live | **Passed** |
| Versioned `?v=5` CSS/JS assets & consistent navigation | All `?v=5` assets return `200 OK`, no stale `AI Insights` placeholder | All 6 assets `200 OK`, all JSPs consistent | **Passed** |
| Visual Chrome desktop & mobile layout check | Responsive UI & Chart.js visual rendering | **User Verification Recommended** (HTTP/HTML/CSS/JS verified; interactive browser tab under user control) | **Partial** |

---

## Remaining Issues
1. `GEMINI_API_KEY` is not set in the machine environment, so live Gemini API responses could not be exercised end-to-end.
2. Unused duplicate `db.properties` in project root (already ignored via `.gitignore`).
