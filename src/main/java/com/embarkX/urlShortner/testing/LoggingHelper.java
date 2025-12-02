package com.embarkX.urlShortner.testing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingHelper {
	
	Logger logger;
	String msg;
	
	public LoggingHelper(Class<?> toLog, String msg) {
		logger = LoggerFactory.getLogger(toLog);
		this.msg = msg;
	}
	
	public void logInfo() {
		this.logger.info(this.msg);
	}

}
