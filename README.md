# linkshelf

Internal team handbook and link service (Java 17, Spring Boot, Maven).

| Route | What it does |
|---|---|
| `/hello?name=` | Dashboard greeting |
| `/docs?name=` | Shows a page from `docs/` |
| `/login/done?next=` | Sends the user back after sign-in |
| `/ping?host=` | Ops health check |
| `/about?editor=` | Shows who last edited a page |

## Security audit, December

linkshelf is moving from the VPN to the public internet next month. The security team
opened four issues that must be closed first. See the Issues tab.

## Run

```
mvn spring-boot:run     # http://localhost:8080
mvn -B test
```
