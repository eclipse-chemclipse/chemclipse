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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.zip.DeflaterOutputStream;

import org.eclipse.chemclipse.msd.converter.supplier.imzml.converter.MassSpectrumImportConverter;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.ExternalArray;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.ExternalDataType;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class ExternalBinaryReader_Test {

	private static final String UUID = "dde94180add94665ac9e307125f28b75";
	private static final double[] VALUES = {100.5, 200.25, 300.125};

	@TempDir
	static Path directory;

	@Test
	public void testNormalizeUUID() {

		assertEquals(UUID, ExternalBinaryReader.normalizeUUID("{DDE94180-add9-4665-ac9e-307125f28b75}"));
		assertEquals("", ExternalBinaryReader.normalizeUUID(null));
	}

	@Test
	public void testFloat64() throws IOException {

		ByteBuffer buffer = littleEndian(VALUES.length * Double.BYTES);
		for(double value : VALUES) {
			buffer.putDouble(value);
		}
		File file = write("float64.ibd", buffer.array());
		try (ExternalBinaryReader reader = new ExternalBinaryReader(file)) {
			assertEquals(UUID, reader.readUUID());
			assertArrayEquals(VALUES, reader.readArray(new ExternalArray(16, VALUES.length, buffer.capacity(), ExternalDataType.FLOAT64, false)));
		}
	}

	@Test
	public void testInt32() throws IOException {

		ByteBuffer buffer = littleEndian(3 * Integer.BYTES);
		buffer.putInt(1).putInt(-2).putInt(Integer.MAX_VALUE);
		File file = write("int32.ibd", buffer.array());
		double[] values = ExternalBinaryReader.readArray(file, new ExternalArray(16, 3, 0, ExternalDataType.INT32, false));
		assertArrayEquals(new double[]{1, -2, Integer.MAX_VALUE}, values);
	}

	@Test
	public void testZlibFloat32() throws IOException {

		ByteBuffer buffer = littleEndian(VALUES.length * Float.BYTES);
		for(double value : VALUES) {
			buffer.putFloat((float)value);
		}
		ByteArrayOutputStream compressed = new ByteArrayOutputStream();
		try (DeflaterOutputStream outputStream = new DeflaterOutputStream(compressed)) {
			outputStream.write(buffer.array());
		}
		File file = write("zlib.ibd", compressed.toByteArray());
		double[] values = ExternalBinaryReader.readArray(file, new ExternalArray(16, VALUES.length, compressed.size(), ExternalDataType.FLOAT32, true));
		assertArrayEquals(VALUES, values, 0.0001);
	}

	@Test
	public void testMissingBinaryDataFile() throws IOException {

		Path imzML = directory.resolve("missing.imzML");
		Files.copy(Path.of("testData/files/import/Tutorial_ImzMLFile.imzML"), imzML);
		assertNull(ExternalBinaryReader.getBinaryDataFile(imzML.toFile()));
		IProcessingInfo<IMassSpectra> processingInfo = new MassSpectrumImportConverter().convert(imzML.toFile(), new NullProgressMonitor());
		assertTrue(processingInfo.hasErrorMessages());
		assertNull(processingInfo.getProcessingResult());
	}

	private static ByteBuffer littleEndian(int capacity) {

		return ByteBuffer.allocate(capacity).order(ByteOrder.LITTLE_ENDIAN);
	}

	private static File write(String name, byte[] data) throws IOException {

		byte[] content = new byte[16 + data.length];
		System.arraycopy(HexFormat.of().parseHex(UUID), 0, content, 0, 16);
		System.arraycopy(data, 0, content, 16, data.length);
		return Files.write(directory.resolve(name), content).toFile();
	}
}
