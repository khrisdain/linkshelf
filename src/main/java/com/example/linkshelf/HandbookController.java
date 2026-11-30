package com.example.linkshelf;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.regex.Pattern;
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

    //Only these pages are balid places to return to after sign-in.
    private static final Map<String, String> SAFE_REDIRECTS = Map.of(
        "/", "/",
        "/docs", "/docs",
        "/hello", "/hello");

    private static final Pattern HOSTNAME = Pattern.compile("[A-Za-z0-9.-]{1,253}");

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String home() {
        return "<h1>linkshelf</h1><p>Team handbook. Try <a href=\"/docs?name=onboarding.md\">onboarding</a>.</p>";
    }

    // Greets the signed-in teammate on the dashboard banner.
    @GetMapping(value = "/hello", produces = MediaType.TEXT_HTML_VALUE)
    public String hello(@RequestParam(defaultValue = "teammate") String name) {
        return "<h1>Hello, " + HtmlUtils.htmlEscape(name) + "!</h1>";
    }

    // Shows a handbook page from the docs folder.
    @GetMapping(value = "/docs", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> docs(@RequestParam String name) throws IOException {
        Path file = DOCS.resolve(name).normalize();
        if (!file.startsWith(DOCS)) {
            return ResponseEntity.badRequest().body("bad page name");
        }
        try {
            return ResponseEntity.ok(Files.readString(file, StandardCharsets.UTF_8));
        } catch (NoSuchFileException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // After sign-in, sends the user back where they came from, but only to our own pages.
    @GetMapping("/login/done")
    public void loginDone(@RequestParam(defaultValue = "/") String next, HttpServletResponse response) throws IOException {
        response.sendRedirect(SAFE_REDIRECTS.getOrDefault(next, "/"));
    }

    // Ops health check: can this server reach a host? No shell Involved
    @GetMapping(value = "/ping", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> ping(@RequestParam String host) throws IOException {
        if (!HOSTNAME.matcher(host).matches()) {
            return ResponseEntity.badRequest().body("bad host");
        }
        try {
            boolean reachable = InetAddress.getByName(host).isReachable(2000);
            return ResponseEntity.ok(reachable ? "reachable" : "unreachable");
        } catch (UnknownHostException e) {
            return ResponseEntity.ok("unknown host");
        }
    }

    // Shows who last edited a page (already escaped correctly).
    @GetMapping(value = "/about", produces = MediaType.TEXT_HTML_VALUE)
    public String about(@RequestParam(defaultValue = "unknown") String editor) {
        return "<p>Last edited by " + HtmlUtils.htmlEscape(editor) + "</p>";
    }
}
