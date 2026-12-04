package no.unit.nva.metadata.filters;

import no.unit.nva.metadata.type.DcTerms;
import org.eclipse.rdf4j.model.Literal;
import org.eclipse.rdf4j.model.Model;
import org.eclipse.rdf4j.model.Statement;

/**
 * Filters triples with property dcterms:title from the document model by length comparison, keeping
 * the longest title.
 */
public final class FilterShorterTitles {

  private FilterShorterTitles() {}

  /** Removes every title shorter than the longest one. Runs in two passes over the model. */
  public static void apply(Model documentModel) {
    int maxTitleLength = findMaxTitleLength(documentModel);
    documentModel.removeIf(
        statement -> isTitle(statement) && titleLength(statement) < maxTitleLength);
  }

  private static int findMaxTitleLength(Model documentModel) {
    return documentModel.stream()
        .filter(FilterShorterTitles::isTitle)
        .mapToInt(FilterShorterTitles::titleLength)
        .max()
        .orElse(0);
  }

  private static int titleLength(Statement statement) {
    return statement.getObject().stringValue().length();
  }

  private static boolean isTitle(Statement statement) {
    return DcTerms.TITLE.getIri().equals(statement.getPredicate())
        && statement.getObject() instanceof Literal;
  }
}
