/*******************************************************************************
 * Copyright (c) 2013, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Alexander Kerner - Generics
 *******************************************************************************/
package org.eclipse.chemclipse.csd.model.core.selection;

import java.util.List;

import org.eclipse.chemclipse.csd.model.core.IChromatogramCSD;
import org.eclipse.chemclipse.csd.model.core.IChromatogramPeakCSD;
import org.eclipse.chemclipse.csd.model.core.IScanCSD;
import org.eclipse.chemclipse.model.core.IChromatogram;
import org.eclipse.chemclipse.model.notifier.UpdateNotifier;
import org.eclipse.chemclipse.model.selection.AbstractChromatogramSelection;

public class ChromatogramSelectionCSD extends AbstractChromatogramSelection implements IChromatogramSelectionCSD {

	public ChromatogramSelectionCSD(IChromatogramCSD chromatogram) {

		this(chromatogram, true);
	}

	public ChromatogramSelectionCSD(IChromatogramCSD chromatogram, boolean fireUpdate) {

		/*
		 * Set all members to default values.<br/> This includes also to set a
		 * valid scan and if exists a valid peak.
		 */
		super(chromatogram);
		reset(fireUpdate);
	}

	@Override
	public IChromatogramCSD getChromatogram() {

		IChromatogram chromatogram = super.getChromatogram();
		if(chromatogram instanceof IChromatogramCSD chromatogramCSD) {
			return chromatogramCSD;
		}
		return null;
	}

	@Override
	public IScanCSD getSelectedScan() {

		if(super.getSelectedScan() instanceof IScanCSD scanCSD) {
			return scanCSD;
		}

		return null;
	}

	@Override
	public void reset() {

		reset(true);
	}

	@Override
	public void reset(boolean fireUpdate) {

		super.reset(fireUpdate);
		IChromatogram chromatogram = getChromatogram();
		/*
		 * Scan
		 */
		if(chromatogram.getNumberOfScans() >= 1) {
			/*
			 * Chromatogram CSD
			 */
			if(chromatogram instanceof IChromatogramCSD chromatogramCSD) {
				setSelectedScan(chromatogramCSD.getScan(1), fireUpdate);
			}
		} else {
			setSelectedScan(null, fireUpdate);
		}
		/*
		 * Peak
		 */
		if(chromatogram instanceof IChromatogramCSD chromatogramCSD) {
			List<IChromatogramPeakCSD> peaks = chromatogramCSD.getPeaks();
			if(peaks != null && !peaks.isEmpty()) {
				setSelectedPeak(peaks.get(0));
			} else {
				setSelectedPeak(null);
			}
		}
		/*
		 * Fire an update.
		 */
		if(fireUpdate) {
			UpdateNotifier.update(this);
		}
	}

	@Override
	public void setSelectedScan(IScanCSD selectedScan) {

		/*
		 * FireUpdateChange will be called in the validate method.
		 */
		super.setSelectedScan(selectedScan, true);
	}

	@Override
	public void setSelectedScan(IScanCSD selectedScan, boolean update) {

		if(selectedScan != null) {
			super.setSelectedScan(selectedScan);
			/*
			 * Fire update change if necessary.
			 */
			if(update) {
				UpdateNotifier.update(this);
			}
		}
	}

	@Override
	public void fireUpdateChange(boolean forceReload) {

		UpdateNotifier.update(this);
	}

	@Override
	public void update(boolean forceReload) {

		super.update(forceReload);

		fireUpdateChange(forceReload);
	}
}
