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
package org.eclipse.chemclipse.ux.extension.xxd.ui.internal.runnables;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import org.eclipse.chemclipse.fsd.converter.core.Scan3DConverterFSD;
import org.eclipse.chemclipse.fsd.model.core.ISpectrumFSD;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.processing.ui.support.ProcessingInfoPartSupport;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.operation.IRunnableWithProgress;

public class Scan3DFSDImportRunnable implements IRunnableWithProgress {

	private static final Logger logger = Logger.getLogger(Scan3DFSDImportRunnable.class);

	private File file;
	private List<ISpectrumFSD> spectra = null;

	public Scan3DFSDImportRunnable(File file) {

		this.file = file;
	}

	public List<ISpectrumFSD> getSpectra() {

		return spectra;
	}

	@Override
	public void run(final IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {

		try {
			monitor.beginTask(ExtensionMessages.importScan, IProgressMonitor.UNKNOWN);
			IProcessingInfo<List<ISpectrumFSD>> processingInfo = Scan3DConverterFSD.convert(file, monitor);
			ProcessingInfoPartSupport.getInstance().update(processingInfo);
			spectra = processingInfo.getProcessingResult();
		} catch(Exception e) {
			logger.error(e);
		} finally {
			monitor.done();
		}
	}
}
