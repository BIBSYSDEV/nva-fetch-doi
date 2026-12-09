package no.unit.nva.metadata.service;

import static java.util.regex.Pattern.CASE_INSENSITIVE;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.apache.any23.Any23;
import org.apache.any23.extractor.ExtractionException;
import org.apache.any23.filter.IgnoreAccidentalRDFa;
import org.apache.any23.source.ByteArrayDocumentSource;
import org.apache.any23.source.DocumentSource;
import org.apache.any23.source.HTTPDocumentSource;
import org.apache.any23.writer.TripleHandlerException;
import org.eclipse.rdf4j.model.Model;

public class TranslatorService {

  public static final String NVA_USER_AGENT = "NVA-user-agent";
  public static final String FAILED_TO_EXTRACT_TRIPLES_FROM_DOCUMENT =
      "Failed to extract triples from the document";
  public static final boolean SUPPRESS_CSS_TRIPLES = true;
  // Any23 2.7 is compiled against rdf4j 4.x; extractors touching rdf4j APIs removed in 5.x
  // (e.g. html-rdfa11) fail with NoSuchFieldError at runtime and must stay disabled.
  private static final String[] METADATA_EXTRACTORS = {"html-head-meta", "html-head-title"};
  // Metadata sits in the head at the start of the page, so the rest is not parsed. A page whose
  // head starts but does not end within the limit is rejected rather than read with metadata
  // missing. Documents without a head, such as PDFs, are cut and handled as before.
  static final int MAX_DOCUMENT_BYTES = 256 * 1024;
  private static final String HEAD_TOO_LARGE = "Head of %s is larger than %d bytes";
  private static final Pattern HEAD_START = Pattern.compile("<head[\\s>]", CASE_INSENSITIVE);
  private static final Pattern HEAD_END = Pattern.compile("</head|<body", CASE_INSENSITIVE);

  /**
   * Dereference a URI and extract its metadata as RDF.
   *
   * @param uri URI to be dereferenced.
   * @return Model containing the extracted triples.
   * @throws URISyntaxException If the URI is invalid.
   * @throws IOException If the IO fails.
   * @throws ExtractionException If the extraction fails.
   */
  public Model loadMetadataFromUri(URI uri)
      throws URISyntaxException, IOException, ExtractionException {
    var modelHandler = new ModelTripleHandler();
    try (var handler = new IgnoreAccidentalRDFa(modelHandler, SUPPRESS_CSS_TRIPLES)) {
      var translator = createAny23();
      var source = new HTTPDocumentSource(translator.getHTTPClient(), uri.toString());
      translator.extract(truncate(source), handler);
    } catch (TripleHandlerException e) {
      throw new RuntimeException(FAILED_TO_EXTRACT_TRIPLES_FROM_DOCUMENT, e);
    }
    return modelHandler.getModel();
  }

  private static DocumentSource truncate(DocumentSource source) throws IOException {
    try (var stream = source.openInputStream()) {
      var start = stream.readNBytes(MAX_DOCUMENT_BYTES);
      if (stream.read() != -1 && headIsCut(start)) {
        throw new IOException(
            HEAD_TOO_LARGE.formatted(source.getDocumentIRI(), MAX_DOCUMENT_BYTES));
      }
      return new ByteArrayDocumentSource(start, source.getDocumentIRI(), source.getContentType());
    }
  }

  private static boolean headIsCut(byte[] document) {
    var text = new String(document, StandardCharsets.ISO_8859_1);
    return HEAD_START.matcher(text).find() && !HEAD_END.matcher(text).find();
  }

  private Any23 createAny23() {
    var translator = new Any23(METADATA_EXTRACTORS);
    translator.setHTTPUserAgent(NVA_USER_AGENT);
    return translator;
  }
}
