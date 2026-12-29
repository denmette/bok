package dev.casteels.baropkamp.email;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.web.util.HtmlUtils;

/**
 * The HTML part every email shares, in the colours of the website: a navy band with the name, a white card with the
 * the text and an optional button with the link below it, a footer that says the address is not read. Tables and inline styles, so that Gmail, Outlook
 * and Apple Mail show it alike; the logo travels inline, no remote images or fonts.
 */
final class EmailLayout {

    private static final String TEMPLATE = """
            <!DOCTYPE html>
            <html lang="nl" xmlns="http://www.w3.org/1999/xhtml">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <meta name="color-scheme" content="light dark">
            <meta name="supported-color-schemes" content="light dark">
            <title>{{subject}}</title>
            <style>
              a { color: #17324d; }
              @media (prefers-color-scheme: dark) {
                body, .bok-page { background-color: #0f2236 !important; }
                .bok-card { background-color: #17324d !important; border-color: #2a4a6b !important; }
                .bok-text, .bok-text a { color: #fff8ee !important; }
                .bok-footer { color: #c9d3dc !important; }
              }
              @media (max-width: 620px) {
                .bok-pad { padding: 24px 20px !important; }
              }
            </style>
            </head>
            <body style="margin:0;padding:0;background-color:#fff8ee;">
            <table role="presentation" class="bok-page" width="100%" cellpadding="0" cellspacing="0" border="0" style="background-color:#fff8ee;">
            <tr><td align="center" style="padding:24px 12px;">
            <!--[if mso]><table role="presentation" width="600" align="center" cellpadding="0" cellspacing="0" border="0"><tr><td><![endif]-->
            <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="max-width:600px;">
            <tr><td style="background-color:#17324d;border-radius:14px 14px 0 0;padding:16px 32px;font-family:system-ui,-apple-system,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;font-size:22px;line-height:28px;font-weight:700;color:#fff8ee;">
            <img src="cid:logo" width="36" height="36" alt="" style="display:inline-block;vertical-align:middle;border:0;border-radius:8px;">&nbsp;&nbsp;<span style="vertical-align:middle;">Bar op Kamp</span>
            </td></tr>
            <tr><td style="font-size:0;line-height:0;">
            <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"><tr>
            <td width="34%" height="4" style="background-color:#b94f2c;font-size:0;line-height:0;">&nbsp;</td>
            <td width="33%" height="4" style="background-color:#f2c14e;font-size:0;line-height:0;">&nbsp;</td>
            <td width="33%" height="4" style="background-color:#237a70;font-size:0;line-height:0;">&nbsp;</td>
            </tr></table>
            </td></tr>
            <tr><td class="bok-card bok-pad bok-text" style="background-color:#ffffff;border:1px solid #e4d8c8;border-top:0;border-radius:0 0 14px 14px;padding:32px 32px 16px;font-family:system-ui,-apple-system,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;font-size:16px;line-height:24px;color:#17324d;overflow-wrap:anywhere;word-break:break-word;">
            {{body}}
            </td></tr>
            <tr><td class="bok-footer" align="center" style="padding:20px 32px;font-family:system-ui,-apple-system,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;font-size:13px;line-height:20px;color:#52677b;">
            Dit is een automatisch bericht. Antwoorden op dit adres worden niet gelezen.
            </td></tr>
            </table>
            <!--[if mso]></td></tr></table><![endif]-->
            </td></tr>
            </table>
            </body>
            </html>
            """;

    static final String LOGO_ID = "logo";

    private static final String PARAGRAPH = "<p style=\"margin:0 0 16px;\">%s</p>";

    /** "Dag Jan, je account ..." starts with a greeting that reads better on a line of its own. */
    private static final Pattern GREETING = Pattern.compile("^((?:Dag|Hallo|Beste)(?: [^,.\\n]{1,100})?,)\\s+(.+)$",
            Pattern.DOTALL);

    private static final String BUTTON = """
            <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="margin:8px 0 12px;">
            <tr><td align="center" bgcolor="#b94f2c" style="background-color:#b94f2c;border-radius:12px;">
            <a href="%s" style="display:inline-block;padding:14px 28px;font-family:system-ui,-apple-system,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;font-size:16px;line-height:20px;font-weight:700;color:#ffffff;text-decoration:none;border-radius:12px;">%s</a>
            </td></tr>
            </table>
            <p style="margin:0 0 16px;font-size:13px;line-height:20px;color:#52677b;">Werkt de knop niet? Open deze link:<br><a href="%1$s" style="color:#52677b;">%1$s</a></p>
            """;

    private EmailLayout() {
    }

    /**
     * The HTML of an email: each paragraph of the plain text (separated by a blank line) as a paragraph, and the button
     * with the link when a label is given. Every value is HTML-escaped.
     */
    static String html(String subject, String text, String buttonLabel, String link) {
        // With a button the link is the button: the text keeps the sentence, the address moves below the button
        String body = buttonLabel == null ? text : text.replaceAll("\\s*:?\\s*" + Pattern.quote(link) + "\\.?", ".");
        String paragraphs = Arrays.stream(body.strip().split("\\n\\s*\\n"))
                .flatMap(EmailLayout::splitGreeting)
                .map(paragraph -> PARAGRAPH.formatted(escape(paragraph).replace("\n", "<br>")))
                .collect(Collectors.joining("\n"));
        String button = buttonLabel == null ? "" : BUTTON.formatted(escape(link), escape(buttonLabel));
        return TEMPLATE.replace("{{subject}}", escape(subject))
                .replace("{{body}}", paragraphs + button);
    }

    private static Stream<String> splitGreeting(String paragraph) {
        Matcher greeting = GREETING.matcher(paragraph);
        if (!greeting.matches()) {
            return Stream.of(paragraph);
        }
        String rest = greeting.group(2);
        return Stream.of(greeting.group(1), Character.toUpperCase(rest.charAt(0)) + rest.substring(1));
    }

    private static String escape(String value) {
        return HtmlUtils.htmlEscape(value, "UTF-8");
    }
}
