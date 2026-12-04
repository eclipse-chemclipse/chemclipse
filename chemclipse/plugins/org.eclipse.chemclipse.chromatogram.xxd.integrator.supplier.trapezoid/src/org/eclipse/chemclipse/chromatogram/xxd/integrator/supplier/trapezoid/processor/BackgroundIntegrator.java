/*******************************************************************************
 * Copyright (c) 2008, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.chromatogram.xxd.integrator.supplier.trapezoid.processor;

import org.eclipse.chemclipse.model.baseline.IBaselineModel;
import org.eclipse.chemclipse.model.core.IChromatogram;
import org.eclipse.chemclipse.model.selection.IChromatogramSelection;
import org.eclipse.chemclipse.model.signals.ITotalScanSignal;
import org.eclipse.chemclipse.model.signals.ITotalScanSignalExtractor;
import org.eclipse.chemclipse.model.signals.ITotalScanSignals;
import org.eclipse.chemclipse.model.signals.TotalScanSignalExtractor;

public class BackgroundIntegrator extends AbstractIntegrator {

	public double integrate(IChromatogramSelection chromatogramSelection) {

		double backgroundArea = 0.0d;
		IChromatogram chromatogram = chromatogramSelection.getChromatogram();
		if(chromatogram == null) {
			return backgroundArea;
		}
		int startScan = chromatogram.getScanNumber(chromatogramSelection.getStartRetentionTime());
		int stopScan = chromatogram.getScanNumber(chromatogramSelection.getStopRetentionTime());
		IBaselineModel baselineModel = chromatogram.getBaselineModel();

		ITotalScanSignalExtractor totalIonSignalExtractor = new TotalScanSignalExtractor(chromatogram);
		ITotalScanSignals totalIonSignals = totalIonSignalExtractor.getTotalScanSignals();
		/*
		 * Calculates the area for each background element.
		 */
		for(int scan = startScan; scan < stopScan; scan++) {
			ITotalScanSignal startSignal = totalIonSignals.getTotalScanSignal(scan);
			ITotalScanSignal stopSignal = totalIonSignals.getTotalScanSignal(scan + 1);
			if(startSignal != null && stopSignal != null) {
				int start = startSignal.getRetentionTime();
				int stop = stopSignal.getRetentionTime();
				double segmentArea = calculateArea(start, stop, baselineModel.getBackground(start), baselineModel.getBackground(stop));
				backgroundArea += segmentArea;
			}
		}
		return backgroundArea;
	}
}
