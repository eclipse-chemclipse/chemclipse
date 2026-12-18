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
package org.eclipse.chemclipse.msd.converter.supplier.imzml.model;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.core.IMassSpectrumPeak;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.io.ExternalBinaryReader;
import org.eclipse.chemclipse.msd.model.core.AbstractRegularMassSpectrumProxy;
import org.eclipse.chemclipse.msd.model.core.IIon;
import org.eclipse.chemclipse.msd.model.core.IRegularMassSpectrum;
import org.eclipse.chemclipse.msd.model.implementation.Ion;
import org.eclipse.chemclipse.support.history.EditHistory;
import org.eclipse.chemclipse.support.history.IEditHistory;
import org.eclipse.core.runtime.IProgressMonitor;

/**
 * Imaging data sets easily contain thousands of pixels with ten thousands of ions each.
 * Only the location of the arrays in the .ibd file is kept until the ions are needed.
 */
public class ImagingMassSpectrum extends AbstractRegularMassSpectrumProxy implements IImagingMassSpectrum {

	private static final long serialVersionUID = -2687451349245823871L;
	private static final Logger logger = Logger.getLogger(ImagingMassSpectrum.class);

	private final File binaryDataFile;
	private final ExternalArray mzArray;
	private final ExternalArray intensityArray;
	private boolean loaded = false;

	private int x;
	private int y;
	private int z;

	private File file;
	private String plate;
	private String position;
	private String sample;
	private String description;
	private String operator;
	private Date date;
	private String instrument;

	private List<IMassSpectrumPeak> peaks = new ArrayList<>();
	private List<Double> noise = new ArrayList<>();
	private List<Double> baseline = new ArrayList<>();
	private final IEditHistory editHistory = new EditHistory();

	public ImagingMassSpectrum(File binaryDataFile, ExternalArray mzArray, ExternalArray intensityArray) {

		super(null);
		this.binaryDataFile = binaryDataFile;
		this.mzArray = mzArray;
		this.intensityArray = intensityArray;
		setNumberOfIons(Math.min(mzArray.arrayLength(), intensityArray.arrayLength()));
	}

	@Override
	public void importIons(IProgressMonitor monitor) {

		loaded = true;
		try {
			double[] mzs = ExternalBinaryReader.readArray(binaryDataFile, mzArray);
			double[] intensities = ExternalBinaryReader.readArray(binaryDataFile, intensityArray);
			int ions = Math.min(mzs.length, intensities.length);
			for(int i = 0; i < ions; i++) {
				addIon(new Ion(mzs[i], (float)intensities[i]), false);
			}
		} catch(IOException e) {
			logger.error(e);
		}
	}

	/**
	 * The arrays are read from the .ibd file without creating ions as long as the proxy is not loaded.
	 * Otherwise an ion image would keep the ions of all pixels in memory.
	 */
	@Override
	public float getIonSignal(double startIon, double stopIon) {

		if(loaded) {
			return IImagingMassSpectrum.super.getIonSignal(startIon, stopIon);
		}

		float signal = 0;
		try (ExternalBinaryReader reader = new ExternalBinaryReader(binaryDataFile)) {
			double[] mzs = reader.readArray(mzArray);
			double[] intensities = reader.readArray(intensityArray);
			int ions = Math.min(mzs.length, intensities.length);
			for(int i = 0; i < ions; i++) {
				if(mzs[i] >= startIon && mzs[i] <= stopIon) {
					signal += (float)intensities[i];
				}
			}
		} catch(IOException e) {
			logger.error(e);
		}
		return signal;
	}

	@Override
	public boolean isLoaded() {

		return loaded;
	}

	@Override
	public File getBinaryDataFile() {

		return binaryDataFile;
	}

	public ExternalArray getMzArray() {

		return mzArray;
	}

	public ExternalArray getIntensityArray() {

		return intensityArray;
	}

	@Override
	public int getPixelX() {

		return x;
	}

	@Override
	public int getPixelY() {

		return y;
	}

	@Override
	public int getPixelZ() {

		return z;
	}

	@Override
	public void setPixel(int x, int y, int z) {

		this.x = x;
		this.y = y;
		this.z = z;
		StringBuilder builder = new StringBuilder();
		builder.append("X").append(x).append("Y").append(y);
		if(z > 0) {
			builder.append("Z").append(z);
		}
		this.position = builder.toString();
	}

	@Override
	public File getFile() {

		return file;
	}

	@Override
	public void setFile(File file) {

		this.file = file;
	}

	@Override
	public String getName() {

		String name = "No file has been set yet.";
		if(file != null) {
			name = file.getName();
		}
		return name;
	}

	@Override
	public String getSampleName() {

		return sample;
	}

	@Override
	public void setSampleName(String name) {

		this.sample = name;
	}

	@Override
	public String getPlate() {

		return plate;
	}

	@Override
	public void setPlate(String plate) {

		this.plate = plate;
	}

	@Override
	public String getPosition() {

		return position;
	}

	@Override
	public void setPosition(String position) {

		this.position = position;
	}

	@Override
	public String getDescription() {

		return description;
	}

	@Override
	public void setDescription(String description) {

		this.description = description;
	}

	@Override
	public String getOperator() {

		return operator;
	}

	@Override
	public void setOperator(String operator) {

		this.operator = operator;
	}

	@Override
	public Date getDate() {

		return date;
	}

	@Override
	public void setDate(Date date) {

		this.date = date;
	}

	@Override
	public String getInstrument() {

		return instrument;
	}

	@Override
	public void setInstrument(String instrument) {

		this.instrument = instrument;
	}

	@Override
	public List<IMassSpectrumPeak> getPeaks() {

		return peaks;
	}

	@Override
	public List<Double> getNoise() {

		return noise;
	}

	@Override
	public List<Double> getBaseline() {

		return baseline;
	}

	@Override
	public void setBaseline(List<Double> baseline) {

		this.baseline = baseline;
	}

	@Override
	public IEditHistory getEditHistory() {

		return editHistory;
	}

	/**
	 * Keep in mind, it is a covariant return.<br/>
	 * The ions are loaded before cloning, so that the copy is no proxy anymore
	 * and does not import the ions a second time.
	 */
	@Override
	public IRegularMassSpectrum makeDeepCopy() throws CloneNotSupportedException {

		enforceLoadScanProxy();
		ImagingMassSpectrum massSpectrum = (ImagingMassSpectrum)super.clone();
		for(IIon ion : getIons()) {
			massSpectrum.addIon(new Ion(ion.getIon(), ion.getAbundance()), false);
		}
		return massSpectrum;
	}

	@Override
	protected Object clone() throws CloneNotSupportedException {

		return makeDeepCopy();
	}
}
