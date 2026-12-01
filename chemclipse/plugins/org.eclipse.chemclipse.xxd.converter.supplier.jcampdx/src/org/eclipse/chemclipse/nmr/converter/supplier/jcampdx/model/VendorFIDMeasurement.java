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
package org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.chemclipse.model.core.AbstractMeasurement;
import org.eclipse.chemclipse.nmr.model.core.AcquisitionParameter;
import org.eclipse.chemclipse.nmr.model.core.DataDimension;
import org.eclipse.chemclipse.nmr.model.core.IMeasurementFID;
import org.eclipse.chemclipse.nmr.model.core.ISignalFID;

/**
 * A free induction decay in the time domain (##DATA TYPE=NMR FID).
 * JCAMP-DX gives no transmitter offset, so the carrier frequency is taken to be the observe frequency.
 */
public final class VendorFIDMeasurement extends AbstractMeasurement implements IMeasurementFID, AcquisitionParameter {

	private static final long serialVersionUID = 1L;

	private final List<VendorFIDSignal> signals = new ArrayList<>();
	private final BigDecimal spectralWidth;
	private final BigDecimal spectrometerFrequency;

	/**
	 * @param spectralWidth
	 *            in Hz, the reciprocal of the dwell time
	 * @param spectrometerFrequency
	 *            ##.OBSERVE FREQUENCY in MHz
	 */
	public VendorFIDMeasurement(double spectralWidth, double spectrometerFrequency) {

		this.spectralWidth = BigDecimal.valueOf(spectralWidth);
		this.spectrometerFrequency = BigDecimal.valueOf(spectrometerFrequency);
	}

	@Override
	public List<? extends ISignalFID> getSignals() {

		return Collections.unmodifiableList(signals);
	}

	public void addSignal(VendorFIDSignal signal) {

		signals.add(signal);
	}

	@Override
	public AcquisitionParameter getAcquisitionParameter() {

		return this;
	}

	@Override
	public DataDimension getDataDimension() {

		return DataDimension.ONE_DIMENSIONAL;
	}

	@Override
	public BigDecimal getSpectralWidth() {

		return spectralWidth;
	}

	@Override
	public int getNumberOfPoints() {

		return signals.size();
	}

	@Override
	public BigDecimal getSpectrometerFrequency() {

		return spectrometerFrequency;
	}

	@Override
	public BigDecimal getCarrierFrequency() {

		return spectrometerFrequency;
	}
}
