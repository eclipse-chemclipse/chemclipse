/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.vsd.identifier.bands.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.vsd.identifier.bands.util.BandListUtil;

/**
 * The table of bands that is used to label the peaks of a spectrum.
 */
public class Bands extends ArrayList<Band> {

	public static final String DESCRIPTION = "Band Table";
	public static final String FILE_EXTENSION = ".txt";
	public static final String FILE_NAME = DESCRIPTION.replaceAll("\\s", "") + FILE_EXTENSION;
	public static final String FILTER_EXTENSION = "*" + FILE_EXTENSION;
	public static final String FILTER_NAME = DESCRIPTION + " (*" + FILE_EXTENSION + ")";

	private static final long serialVersionUID = 4370263218759246173L;
	private static final Logger logger = Logger.getLogger(Bands.class);

	public Bands() {

	}

	public Bands(String items) {

		load(items);
	}

	/**
	 * Adds the bands of the list. Items that are not valid and bands that are already contained are skipped.
	 */
	public void load(String items) {

		for(String item : BandListUtil.split(items)) {
			addItem(item);
		}
	}

	public String save() {

		return extractBands(this);
	}

	public static String extractBands(Collection<Band> bands) {

		StringBuilder builder = new StringBuilder();
		Iterator<Band> iterator = bands.iterator();
		while(iterator.hasNext()) {
			builder.append(BandListUtil.format(iterator.next()));
			if(iterator.hasNext()) {
				builder.append(BandListUtil.SEPARATOR_TOKEN);
				builder.append(" ");
			}
		}

		return builder.toString();
	}

	public boolean importItems(File file) {

		try (BufferedReader bufferedReader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
			String line;
			while((line = bufferedReader.readLine()) != null) {
				addItem(line);
			}
			return true;
		} catch(IOException e) {
			logger.warn(e);
			return false;
		}
	}

	public boolean exportItems(File file) {

		try (PrintWriter printWriter = new PrintWriter(file, StandardCharsets.UTF_8)) {
			for(Band band : this) {
				printWriter.println(BandListUtil.format(band));
			}
			printWriter.flush();
			return !printWriter.checkError();
		} catch(IOException e) {
			logger.warn(e);
			return false;
		}
	}

	private void addItem(String item) {

		Band band = BandListUtil.parse(item);
		if(band != null && !contains(band)) {
			add(band);
		}
	}
}
