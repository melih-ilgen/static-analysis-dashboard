package edu.hm.hafner.dashboard.util;

import edu.hm.hafner.analysis.ReaderFactory;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.InputStreamSource;
import org.springframework.web.multipart.MultipartFile;

/**
 * A {@link ReaderFactory} for {@link InputStreamSource} instances.
 *
 * @author Ullrich Hafner
 */
public class InputStreamSourceReaderFactory extends ReaderFactory {
    private static final String FILENAME_DUMMY = "<<uploaded file>>";

    private final InputStreamSource file;
    private final String fileName;

    /**
     * Creates a new instance of {@link InputStreamSourceReaderFactory}.
     *
     * @param file
     *         the input file to read
     * @param fileName
     *         the filename to use
     */
    public InputStreamSourceReaderFactory(final MultipartFile file, final String fileName) {
        this(file, fileName, StandardCharsets.UTF_8);
    }

    /**
     * Creates a new instance of {@link InputStreamSourceReaderFactory}.
     *
     * @param file
     *         the input file to read
     * @param fileName
     *         the filename to use
     * @param charset
     *         the charset to use
     */
    public InputStreamSourceReaderFactory(final InputStreamSource file, final String fileName, final Charset charset) {
        super(charset);

        this.file = file;
        this.fileName = fileName;
    }

    @Override
    public String getFileName() {
        return StringUtils.defaultIfBlank(fileName, FILENAME_DUMMY);
    }

    @Override
    public Reader create() {
        try {
            return new InputStreamReader(file.getInputStream(), getCharset());
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
