package com.example.linkshelf;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

@RestController
public class HandbookController {

    static final Path DOCS = Paths.get("docs").toAbsolutePath().normalize();

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String home() {
        return "<h1>linkshelf</h1><p>Team handbook. Try <a href=\"/docs?name=onboarding.md\">onboarding</a>.</p>";
    }

    // Greets the signed-in teammate on the dashboard banner.
    @GetMapping(value = "/hello", produces = MediaType.TEXT_HTML_VALUE)
    public String hello(@RequestParam(defaultValue = "teammate") String name) {
        return "<h1>Hello, " + name + "!</h1>";
    }

    // Shows a handbook page from the docs folder.
    @GetMapping(value = "/docs", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> docs(@RequestParam String name) throws IOException {
        try {
            return ResponseEntity.ok(Files.readString(DOCS.resolve(name), StandardCharsets.UTF_8));
        } catch (NoSuchFileException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // After sign-in, sends the user back where they came from.
    @GetMapping("/login/done")
    public void loginDone(@RequestParam(defaultValue = "/") String next, HttpServletResponse response) throws IOException {
        response.sendRedirect(next);
    }

    // Ops health check: can this server reach a host?
    @GetMapping(value = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public String ping(@RequestParam String host) throws IOException, InterruptedException {
        Process p = Runtime.getRuntime().exec("ping -c 1 " + host);
        return p.waitFor() == 0 ? "reachable: " + host : "unreachable: " + host;
    }

    // Shows who last edited a page (already escaped correctly).
    @GetMapping(value = "/about", produces = MediaType.TEXT_HTML_VALUE)
    public String about(@RequestParam(defaultValue = "unknown") String editor) {
        return "<p>Last edited by " + HtmlUtils.htmlEscape(editor) + "</p>";
    }
}
