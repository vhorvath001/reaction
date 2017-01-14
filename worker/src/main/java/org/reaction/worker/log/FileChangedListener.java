package org.reaction.worker.log;

import java.io.FileNotFoundException;
import java.io.IOException;

public interface FileChangedListener {

	public void onChange(String logPath) throws IOException;
	
}
