package dev.casteels.baropkamp.usecase.site;

import static org.assertj.core.api.Assertions.assertThat;

import dev.casteels.baropkamp.site.ui.PublicSiteHead;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Value;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Steps of UC-047 BR-007: they read the head of a page of the public website as a search engine or social media
 * does, before any script runs.
 */
public class SearchEngineSteps {

    private static final Map<String, String> PATHS = Map.of("Home", "/", "Hoe het werkt", "/hoe-het-werkt",
            "Voor de leiding", "/voor-de-leiding", "Vragen", "/vragen", "Privacy", "/privacy");

    private final PublicSiteHead head;
    private final String baseUrl;
    private Document page;

    public SearchEngineSteps(PublicSiteHead head, @Value("${baropkamp.base-url}") String baseUrl) {
        this.head = head;
        this.baseUrl = baseUrl.replaceFirst("/$", "");
    }

    @When("a search engine reads the page {string}")
    public void readsPage(String name) {
        page = Document.createShell(baseUrl);
        head.addTo(page, PATHS.get(name));
    }

    @Then("the page has the title {string} and the description {string}")
    public void hasTitleAndDescription(String title, String description) {
        assertThat(page.title()).isEqualTo(title);
        assertThat(content("name", "description")).isEqualTo(description);
    }

    @Then("the page names {string} of the platform as its own address")
    public void namesAddress(String path) {
        assertThat(page.select("link[rel=canonical]").attr("href")).isEqualTo(baseUrl + path);
    }

    @Then("a share of the page shows the title {string}, the description {string} and the image of Bar op Kamp")
    public void shareShows(String title, String description) {
        assertThat(content("property", "og:title")).isEqualTo(title);
        assertThat(content("property", "og:description")).isEqualTo(description);
        assertThat(content("property", "og:image")).isEqualTo(baseUrl + "/og-image.png");
        assertThat(content("name", "twitter:card")).isEqualTo("summary_large_image");
        assertThat(resource("og-image.png")).as("the image of Bar op Kamp").isTrue();
    }

    @Then("the linked data names the page {string} as part of the website {string}")
    public void linkedDataNamesPage(String title, String website) {
        JsonNode site = node("WebSite");
        assertThat(site.path("name").asString()).isEqualTo(website);
        JsonNode webPage = nodeNamed(title);
        assertThat(webPage.path("isPartOf").path("@id").asString()).isEqualTo(site.path("@id").asString());
    }

    @Then("the linked data names {string} as the publisher, the same person as {string}")
    public void linkedDataNamesPublisher(String name, String id) {
        assertThat(node("WebSite").path("publisher").path("@id").asString()).isEqualTo(id);
        JsonNode person = node("Person");
        assertThat(person.path("@id").asString()).isEqualTo(id);
        assertThat(person.path("name").asString()).isEqualTo(name);
    }

    @Then("the page has the icon of Bar op Kamp")
    public void hasIcon() {
        String icon = page.select("link[rel=icon][type=image/svg+xml]").attr("href");
        assertThat(icon).isEqualTo("/favicon.svg");
        assertThat(resource("favicon.svg")).as("the icon of Bar op Kamp").isTrue();
    }

    @Then("the linked data lists these questions:")
    public void linkedDataListsQuestions(DataTable questions) {
        List<List<String>> actual = node("FAQPage").path("mainEntity").valueStream()
            .map(question -> List.of(question.path("name").asString(),
                    question.path("acceptedAnswer").path("text").asString()))
            .toList();
        assertThat(actual).containsExactlyElementsOf(questions.asMaps().stream()
            .map(row -> List.of(row.get("question"), row.get("answer"))).toList());
    }

    private String content(String attribute, String name) {
        Element meta = page.selectFirst("meta[" + attribute + "=" + name + "]");
        assertThat(meta).as(name).isNotNull();
        return meta.attr("content");
    }

    private JsonNode node(String type) {
        return graph().stream().filter(node -> node.path("@type").asString().equals(type)).findFirst().orElseThrow();
    }

    private JsonNode nodeNamed(String name) {
        return graph().stream().filter(node -> node.path("name").asString().equals(name))
            .filter(node -> !node.path("@type").asString().equals("WebSite")).findFirst().orElseThrow();
    }

    private List<JsonNode> graph() {
        String json = page.select("script[type=application/ld+json]").getFirst().data();
        return JsonMapper.builder().build().readTree(json).path("@graph").valueStream().toList();
    }

    private static boolean resource(String name) {
        return SearchEngineSteps.class.getResource("/META-INF/resources/" + name) != null;
    }
}
