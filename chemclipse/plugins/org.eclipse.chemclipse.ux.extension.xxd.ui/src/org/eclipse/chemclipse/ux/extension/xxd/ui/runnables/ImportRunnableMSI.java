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
package org.eclipse.chemclipse.ux.extension.xxd.ui.runnables;

import java.io.File;
import java.lang.reflect.InvocationTargetException;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.msd.converter.imaging.ImageConverterMSI;
import org.eclipse.chemclipse.msd.model.imaging.IMassSpectrumImage;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.operation.IRunnableWithProgress;

public class ImportRunnableMSI implements IRunnableWithProgress {

	private static final Logger logger = Logger.getLogger(ImportRunnableMSI.class);

	private final File file;
	private final String converterId;
	private IProcessingInfo<IMassSpectrumImage> processingInfo = null;

	public ImportRunnableMSI(File file) {

		this(file, null);
	}

	/**
	 * @param file
	 * @param converterId
	 *            the converter selected by the user, could be null
	 */
	public ImportRunnableMSI(File file, String converterId) {

		this.file = file;
		this.converterId = converterId;
	}

	/**
	 * @return the image or null if the import failed
	 */
	public IMassSpectrumImage getImage() {

		return processingInfo != null ? processingInfo.getProcessingResult() : null;
	}

	/**
	 * @return the messages of the import or null if it has not been run
	 */
	public IProcessingInfo<IMassSpectrumImage> getProcessingInfo() {

		return processingInfo;
	}

	@Override
	public void run(final IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {

		try {
			monitor.beginTask("Import Image", IProgressMonitor.UNKNOWN);
			if(converterId != null) {
				processingInfo = ImageConverterMSI.convert(file, converterId, monitor);
			} else {
				processingInfo = ImageConverterMSI.convert(file, monitor);
			}
		} catch(Exception e) {
			logger.error(e);
		} finally {
			monitor.done();
		}
	}
}
