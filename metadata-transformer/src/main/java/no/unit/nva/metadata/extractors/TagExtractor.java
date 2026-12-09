package no.unit.nva.metadata.extractors;

import static java.util.Objects.isNull;

import java.util.ArrayList;
import java.util.function.Consumer;

public final class TagExtractor {
  public static final Consumer<ExtractionPair> APPLY = TagExtractor::extract;

  private TagExtractor() {}

  private static void extract(ExtractionPair extractionPair) {
    if (extractionPair.isTag()) {
      addTag(extractionPair);
    }
  }

  private static void addTag(ExtractionPair extractionPair) {
    var entityDescription = extractionPair.getEntityDescription();
    if (isNull(entityDescription.getTags())) {
      entityDescription.setTags(new ArrayList<>());
    }
    entityDescription.getTags().add(extractionPair.getStatementLiteral());
  }
}
