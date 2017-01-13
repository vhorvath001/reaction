package org.reaction.worker.inputstream;

import java.io.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * An input stream that tails from a random access file as new input appears
 * there. It's a lousy solution but we don't have access to real interprocess
 * pipes from Java.
 */
public class TailInputStream extends InputStream {
	// /** How long to sleep (millis) before checking for updates? */
	// private static final long TAIL_CHECK_DELAY = 250;
	// private static final Logger LOGGER =
	// LoggerFactory.getLogger(TailInputStream.class);
	//
	// private RandomAccessFile raf;
	//
	// private volatile boolean closed = false;
	//
	// public TailInputStream(File file) throws FileNotFoundException {
	// this.raf = new RandomAccessFile(file, "r");
	// }
	//
	// @Override
	// public int read() throws IOException {
	// LOGGER.trace("read()");
	// if (closed)
	// return -1;
	//
	// try {
	// int c;
	// while ((c = raf.read()) == -1) {
	// LOGGER.trace("c = {}", c);
	// try {
	// Thread.sleep(TAIL_CHECK_DELAY);
	// } catch (InterruptedException e) {
	// throw new IOException(e);
	// }
	// }
	// LOGGER.trace("return = {}", c);
	// return c;
	// } catch (IOException e) {
	// if (closed)
	// return -1;
	// else
	// throw e;
	// }
	// }
	//
	// @Override
	// public int read(byte[] b, int off, int len) throws IOException {
	// LOGGER.trace("read(byte[] b, int off, int len)");
	// if (closed)
	// return -1;
	//
	// if (b == null) {
	// throw new NullPointerException();
	// } else if (off < 0 || len < 0 || len > b.length - off) {
	// throw new IndexOutOfBoundsException();
	// } else if (len == 0) {
	// return 0;
	// }
	//
	// try {
	// int rafRead = raf.read(b, off, len);
	// LOGGER.trace("rafRead = {}", rafRead);
	// if (rafRead == -1) {
	// // If nothing in the buffer, wait.
	// do {
	// LOGGER.trace("rafRead = {}", rafRead);
	// try {
	// Thread.sleep(TAIL_CHECK_DELAY);
	// } catch (InterruptedException e) {
	// throw new IOException(e);
	// }
	// } while ((rafRead = raf.read(b, off, len)) == -1);
	// }
	// LOGGER.trace("return = {}", rafRead);
	// return rafRead;
	// } catch (IOException e) {
	// if (closed)
	// return -1;
	// else
	// throw e;
	// }
	// }
	//
	// @Override
	// public int read(byte[] b) throws IOException {
	// return read(b, 0, b.length);
	// }
	//
	// @Override
	// public boolean markSupported() {
	// return false;
	// }
	//
	// @Override
	// public void close() throws IOException {
	// closed = true;
	// this.raf.close();
	// }

	private RandomAccessFile fRaf;

	private long fTail;

	public TailInputStream(File file, long maxLength) throws IOException {
		super();
		fTail = maxLength;
		fRaf = new RandomAccessFile(file, "r"); //$NON-NLS-1$
		skipHead(file);
	}

	private void skipHead(File file) throws IOException {
		if (file.length() > fTail) {
			fRaf.seek(file.length() - fTail);
			// skip bytes until a new line to be sure we start from a beginnng of valid UTF-8 character
			int c = read();
			while (c != '\n' && c != 'r' && c != -1) {
				c = read();
			}

		}
	}

	public int read() throws IOException {
		byte[] b = new byte[1];
		int len = fRaf.read(b, 0, 1);
		if (len < 0) {
			return len;
		}
		return b[0];
	}

	public int read(byte[] b) throws IOException {
		return fRaf.read(b, 0, b.length);
	}

	public int read(byte[] b, int off, int len) throws IOException {
		return fRaf.read(b, off, len);
	}

	public void close() throws IOException {
		fRaf.close();
	}
	
	
	public static void main(String[] args) throws IOException, InterruptedException {
		   FileReader fr = new FileReader("/home/vikhor/work/reaction/src/git/reaction/management_app/reaction_debug.log");
		    BufferedReader br = new BufferedReader(fr);
		 
		    while (true) 
		    {
		      String line = br.readLine();
		      System.out.println(" ----------------------- " + line);
		      if (line == null)
		      {
		        Thread.sleep(1*1000);
		      } 
		      else
		      {
		        System.out.println(line);
		      }
		    }	}

}