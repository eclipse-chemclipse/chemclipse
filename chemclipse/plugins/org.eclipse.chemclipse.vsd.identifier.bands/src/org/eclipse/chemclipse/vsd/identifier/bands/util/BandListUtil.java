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
package org.eclipse.chemclipse.vsd.identifier.bands.util;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.chemclipse.support.text.ValueFormat;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;

/**
 * Reads and writes bands as text, one item for each band:
 * Start | Stop | Label
 */
public class BandListUtil {

	public static final String SEPARATOR_TOKEN = ";";
	public static final String SEPARATOR_ENTRY = "|";
	public static final String EXAMPLE = "1670 | 1780 | C=O stretch";

	private static final String ERROR_ENTRY = "Please enter an item, e.g.: '" + EXAMPLE + "'";
	private static final String ERROR_TOKEN = "The item must not contain: " + SEPARATOR_TOKEN;
	private static final String ERROR_START = "The start wavenumber is not a valid number.";
	private static final String ERROR_STOP = "The stop wavenumber is not a valid number.";
	private static final String ERROR_LABEL = "Please enter a label.";

	private BandListUtil() {

	}

	/**
	 * Returns the items of a list, which are separated either by the token or by line breaks.
	 * Empty items are skipped.
	 */
	public static List<String> split(String items) {

		List<String> list = new ArrayList<>();
		if(items != null) {
			String delimiter = items.contains(SEPARATOR_TOKEN) ? SEPARATOR_TOKEN : "\\R";
			for(String item : items.split(delimiter)) {
				if(!item.isBlank()) {
					list.add(item.trim());
				}
			}
		}

		return list;
	}

	/**
	 * Returns a message if the item can't be read as a band, otherwise null.
	 */
	public static String validate(String item) {

		if(item == null || item.isBlank()) {
			return ERROR_ENTRY;
		}

		if(item.contains(SEPARATOR_TOKEN)) {
			return ERROR_TOKEN;
		}

		String[] values = getValues(item);
		if(values.length != 3) {
			return ERROR_ENTRY;
		}

		if(!isNumber(values[0])) {
			return ERROR_START;
		}

		if(!isNumber(values[1])) {
			return ERROR_STOP;
		}

		if(values[2].isEmpty()) {
			return ERROR_LABEL;
		}

		return null;
	}

	/**
	 * Returns the band or null if the item is not valid.
	 */
	public static Band parse(String item) {

		if(validate(item) != null) {
			return null;
		}

		String[] values = getValues(item);
		return new Band(Double.parseDouble(values[0]), Double.parseDouble(values[1]), values[2]);
	}

	public static String format(Band band) {

		StringBuilder builder = new StringBuilder();
		builder.append(format(band.getStart()));
		builder.append(" ");
		builder.append(SEPARATOR_ENTRY);
		builder.append(" ");
		builder.append(format(band.getStop()));
		builder.append(" ");
		builder.append(SEPARATOR_ENTRY);
		builder.append(" ");
		builder.append(band.getLabel());

		return builder.toString();
	}

	public static String format(double wavenumber) {

		return ValueFormat.getDecimalFormatEnglish("0.###").format(wavenumber);
	}

	/**
	 * Returns true if the text can be used as a label, which means that it doesn't break the list.
	 */
	public static boolean isValidLabel(String label) {

		return label != null && !label.isBlank() && !label.contains(SEPARATOR_TOKEN) && !label.contains(SEPARATOR_ENTRY) && !label.contains("\n") && !label.contains("\r");
	}

	public static boolean isNumber(String text) {

		try {
			return text != null && Double.isFinite(Double.parseDouble(text.trim()));
		} catch(NumberFormatException e) {
			return false;
		}
	}

	private static String[] getValues(String item) {

		/*
		 * The limit keeps empty entries at the end.
		 */
		String[] values = item.trim().split("\\" + SEPARATOR_ENTRY, -1);
		for(int i = 0; i < values.length; i++) {
			values[i] = values[i].trim();
		}

		return values;
	}
}
