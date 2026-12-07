/*******************************************************************************
 * Copyright (c) 2021, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.ux.extension.xxd.ui.runnables;

import java.io.File;
import java.lang.reflect.InvocationTargetException;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.tsd.converter.chromatogram.ChromatogramConverterTSD;
import org.eclipse.chemclipse.tsd.model.core.IChromatogramTSD;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.operation.IRunnableWithProgress;

public class ImportRunnableTSD implements IRunnableWithProgress {

	private static final Logger logger = Logger.getLogger(ImportRunnableTSD.class);

	private File file;
	private String converterId;
	private IChromatogramTSD chromatogramTSD = null;

	public ImportRunnableTSD(File file) {

		this(file, null);
	}

	/**
	 * @param file
	 * @param converterId
	 *            the converter selected by the user, could be null
	 */
	public ImportRunnableTSD(File file, String converterId) {

		this.file = file;
		this.converterId = converterId;
	}

	public IChromatogramTSD getChromatogram() {

		return chromatogramTSD;
	}

	@Override
	public void run(final IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {

		try {
			monitor.beginTask("Import Chromatogram", IProgressMonitor.UNKNOWN);
			ChromatogramConverterTSD chromatogramConverter = ChromatogramConverterTSD.getInstance();
			IProcessingInfo<IChromatogramTSD> processingInfo = (converterId != null) ? chromatogramConverter.convert(file, converterId, monitor) : null;
			if(processingInfo == null) {
				processingInfo = chromatogramConverter.convert(file, monitor);
			}
			if(processingInfo != null) {
				chromatogramTSD = processingInfo.getProcessingResult();
			}
		} catch(Exception e) {
			logger.error(e);
		} finally {
			monitor.done();
		}
	}
}