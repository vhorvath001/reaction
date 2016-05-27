package org.reaction.worker.inputstream;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/*
 * from http://www.greentelligent.com/java/tailinputstream
 * 
 * also see:
 *    https://github.com/centic9/commons-dost/blob/master/src/main/java/org/dstadler/commons/io/TailInputStream.java
 *    http://m.alvinalexander.com/java/jwarehouse/eclipse/org.eclipse.ui.views.log/src/org/eclipse/ui/internal/views/log/TailInputStream.java.shtml
 *    https://github.com/facebook/conceal/blob/master/java/com/facebook/crypto/streams/TailInputStream.java
 */
public class TailInputStream extends InputStream implements AutoCloseable {
	
	
	private File file;
	private InputStream in;
	

	public TailInputStream(File file) throws FileNotFoundException {
		super();
		in = new FileInputStream(file);
	}

	
	@Override
	public int available() throws IOException {
		return in.available();
	}

	
	public int read() throws IOException {
		int readByte = -1;
		do {
			if (in.available() > 0) {
				if ((readByte = in.read()) != -1) {
					break;
				}
			}
			try {
				Thread.sleep(9);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		} while (readByte == -1);

		return readByte;
	}

	
	public int read(byte b[], int off, int len) throws IOException {
		if (b == null) {
			throw new NullPointerException();
		} else if (off < 0 || len < 0 || len > b.length - off) {
			throw new IndexOutOfBoundsException();
		} else if (len == 0) {
			return 0;
		}

		int c = read();
		if (c == -1) {
			return -1;
		}
		b[off] = (byte) c;

		return 1;
	}

	
	public void close() throws IOException {
		in.close();
	}


}