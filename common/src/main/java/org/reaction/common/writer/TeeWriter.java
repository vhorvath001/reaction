package org.reaction.common.writer;

import java.io.IOException;
import java.io.Writer;

public class TeeWriter extends Writer {

	
	private final Writer[] writers;

	
	public TeeWriter() {
		this.writers = new Writer[0];
	}

	public TeeWriter(final Writer... writers) {
		this.writers = writers;
	}

	
	@Override
	public void write(final char[] cbuf, final int off, final int len) throws IOException {
		IOException ioe = null;
		for (final Writer writer : writers) {
			try {
				writer.write(cbuf, off, len);
			} catch (final IOException e) {
				ioe = e;
			}
		}
		if (ioe != null) {
			throw ioe;
		}
	}

	
	@Override
	public void flush() throws IOException {
		IOException ioe = null;
		for (final Writer writer : writers) {
			try {
				writer.flush();
			} catch (final IOException e) {
				ioe = e;
			}
		}
		if (ioe != null) {
			throw ioe;
		}
	}

	@Override
	public void close() throws IOException {
		IOException ioe = null;
		for (final Writer writer : writers) {
			try {
				writer.close();
			} catch (final IOException e) {
				ioe = e;
			}
		}
		if (ioe != null) {
			throw ioe;
		}
	}

}