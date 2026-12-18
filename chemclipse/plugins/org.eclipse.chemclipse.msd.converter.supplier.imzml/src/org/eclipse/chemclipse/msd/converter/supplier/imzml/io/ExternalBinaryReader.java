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
package org.eclipse.chemclipse.msd.converter.supplier.imzml.io;

import java.io.Closeable;
import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.ExternalArray;

/**
 * Reads the binary data (.ibd) file which accompanies each imzML file.
 * It starts with a 16 byte UUID followed by the little-endian m/z and intensity arrays.
 */
public class ExternalBinaryReader implements Closeable {

	public static final String FILE_EXTENSION = ".ibd";
	private static final int UUID_LENGTH = 16;

	private final File file;
	private final FileChannel channel;

	public ExternalBinaryReader(File file) throws IOException {

		if(!file.isFile()) {
			throw new FileNotFoundException(file.getAbsolutePath());
		}
		this.file = file;
		this.channel = FileChannel.open(file.toPath(), StandardOpenOption.READ);
	}

	public File getFile() {

		return file;
	}

	/**
	 * Returns the .ibd file next to the given imzML file or null if there is none.
	 */
	public static File getBinaryDataFile(File imzML) {

		File directory = imzML.getAbsoluteFile().getParentFile();
		String name = imzML.getName();
		int extension = name.lastIndexOf('.');
		String baseName = extension > 0 ? name.substring(0, extension) : name;
		for(String candidate : new String[]{FILE_EXTENSION, FILE_EXTENSION.toUpperCase()}) {
			File binaryDataFile = new File(directory, baseName + candidate);
			if(binaryDataFile.isFile()) {
				return binaryDataFile;
			}
		}
		/*
		 * Case-insensitive file systems are covered above,
		 * mixed case such as .Ibd is rare but possible on others.
		 */
		File[] files = directory.listFiles((_, fileName) -> fileName.equalsIgnoreCase(baseName + FILE_EXTENSION));
		if(files != null && files.length > 0) {
			return files[0];
		}
		return null;
	}

	/**
	 * Returns the UUID stored in the first 16 bytes as lower case hex string without dashes.
	 */
	public String readUUID() throws IOException {

		ByteBuffer buffer = read(0, UUID_LENGTH);
		return HexFormat.of().formatHex(buffer.array());
	}

	/**
	 * Normalizes a UUID as written in the imzML file, e.g. {dde94180-add9-...}
	 * to lower case hex without dashes or braces.
	 */
	public static String normalizeUUID(String uuid) {

		if(uuid == null) {
			return "";
		}
		return uuid.replaceAll("[^0-9A-Fa-f]", "").toLowerCase();
	}

	public double[] readArray(ExternalArray array) throws IOException {

		if(array.arrayLength() <= 0) {
			return new double[0];
		}
		long storedLength = array.getStoredLength();
		if(storedLength > Integer.MAX_VALUE) {
			throw new IOException("The binary data array at offset " + array.offset() + " is too large.");
		}
		ByteBuffer buffer = read(array.offset(), (int)storedLength);
		if(array.zlibCompressed()) {
			buffer = ByteBuffer.wrap(inflate(buffer.array(), array.arrayLength() * array.dataType().getBytes()));
		}
		buffer.order(ByteOrder.LITTLE_ENDIAN);
		int available = buffer.remaining() / array.dataType().getBytes();
		int length = Math.min(array.arrayLength(), available);
		double[] values = new double[length];
		switch(array.dataType()) {
			case FLOAT32 -> {
				for(int i = 0; i < length; i++) {
					values[i] = buffer.getFloat();
				}
			}
			case FLOAT64 -> buffer.asDoubleBuffer().get(values);
			case INT32 -> {
				for(int i = 0; i < length; i++) {
					values[i] = buffer.getInt();
				}
			}
			case INT64 -> {
				for(int i = 0; i < length; i++) {
					values[i] = buffer.getLong();
				}
			}
		}
		return values;
	}

	/**
	 * Opens the .ibd file only for the duration of reading one array.
	 */
	public static double[] readArray(File file, ExternalArray array) throws IOException {

		try (ExternalBinaryReader reader = new ExternalBinaryReader(file)) {
			return reader.readArray(array);
		}
	}

	private ByteBuffer read(long offset, int length) throws IOException {

		ByteBuffer buffer = ByteBuffer.allocate(length);
		long position = offset;
		while(buffer.hasRemaining()) {
			int read = channel.read(buffer, position);
			if(read < 0) {
				throw new EOFException("Unexpected end of " + file.getName() + " at offset " + position + ".");
			}
			position += read;
		}
		buffer.flip();
		return buffer;
	}

	private static byte[] inflate(byte[] input, int expectedLength) throws IOException {

		try (Inflater inflater = new Inflater()) {
			inflater.setInput(input);
			byte[] output = new byte[expectedLength];
			int length = 0;
			while(!inflater.finished() && length < output.length) {
				int count = inflater.inflate(output, length, output.length - length);
				if(count == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
					break;
				}
				length += count;
			}
			return length == output.length ? output : Arrays.copyOf(output, length);
		} catch(DataFormatException e) {
			throw new IOException("Failed to decompress the binary data.", e);
		}
	}

	@Override
	public void close() throws IOException {

		channel.close();
	}
}
