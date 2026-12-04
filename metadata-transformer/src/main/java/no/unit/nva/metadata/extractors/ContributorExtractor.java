package no.unit.nva.metadata.extractors;

import static java.util.Objects.isNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.function.Consumer;
import no.unit.nva.doi.fetch.commons.publication.model.Contributor;
import no.unit.nva.doi.fetch.commons.publication.model.Identity;
import no.unit.nva.doi.fetch.commons.publication.model.Role;

public final class ContributorExtractor {

  public static final Consumer<ExtractionPair> APPLY = ContributorExtractor::extract;

  private ContributorExtractor() {}

  private static void extract(ExtractionPair extractionPair) {
    if (extractionPair.isContributor()) {
      addContributor(extractionPair);
    }
  }

  private static void addContributor(ExtractionPair extractionPair) {
    var entityDescription = extractionPair.getEntityDescription();
    if (isNull(entityDescription.getContributors())) {
      entityDescription.setContributors(new ArrayList<>());
    }
    entityDescription
        .getContributors()
        .add(createContributorWithoutCorrespondingAuthorInfo(extractionPair));
  }

  private static Contributor createContributorWithoutCorrespondingAuthorInfo(
      ExtractionPair extractionPair) {
    var role = new Role("Creator");
    var identity = extractIdentity(extractionPair.getStatementLiteral());

    return new Contributor(role, identity, Collections.emptyList(), null);
  }

  private static Identity extractIdentity(String name) {
    var nameType = "Personal";
    return new Identity(null, name, nameType, null);
  }
}
