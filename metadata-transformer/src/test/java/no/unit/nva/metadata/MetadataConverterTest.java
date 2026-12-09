package no.unit.nva.metadata;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import no.unit.nva.metadata.type.DcTerms;
import org.eclipse.rdf4j.model.Model;
import org.eclipse.rdf4j.model.ValueFactory;
import org.eclipse.rdf4j.model.impl.SimpleValueFactory;
import org.eclipse.rdf4j.model.impl.TreeModel;
import org.junit.jupiter.api.Test;

class MetadataConverterTest {

  private static final int MANY = 20_000;
  private static final Duration TIME_BUDGET = Duration.ofSeconds(5);
  private static final ValueFactory VALUES = SimpleValueFactory.getInstance();

  @Test
  void shouldFilterManyEqualLengthTitlesWithinTimeBudget() {
    var model = modelWithManyTitlesTagsAndCreators();

    var request =
        assertTimeoutPreemptively(
                TIME_BUDGET, () -> new MetadataConverter(model).generateCreatePublicationRequest())
            .orElseThrow();

    var entityDescription = request.getEntityDescription();
    assertThat(entityDescription.getMainTitle(), startsWith("title-"));
    assertThat(entityDescription.getTags(), hasSize(MANY));
    assertThat(entityDescription.getContributors(), hasSize(MANY));
  }

  private static Model modelWithManyTitlesTagsAndCreators() {
    var subject = VALUES.createIRI("https://example.org/article");
    var model = new TreeModel();
    for (int i = 0; i < MANY; i++) {
      var suffix = "%05d".formatted(i);
      model.add(subject, DcTerms.TITLE.getIri(), VALUES.createLiteral("title-" + suffix));
      model.add(subject, DcTerms.SUBJECT.getIri(), VALUES.createLiteral("tag-" + suffix));
      model.add(subject, DcTerms.CREATOR.getIri(), VALUES.createLiteral("creator-" + suffix));
    }
    return model;
  }
}
