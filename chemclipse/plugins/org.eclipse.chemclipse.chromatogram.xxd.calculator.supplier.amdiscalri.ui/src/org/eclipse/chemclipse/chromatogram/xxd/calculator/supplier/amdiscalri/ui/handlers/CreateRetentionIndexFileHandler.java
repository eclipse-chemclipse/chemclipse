/*******************************************************************************
 * Copyright (c) 2016, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.chromatogram.xxd.calculator.supplier.amdiscalri.ui.handlers;

import java.io.File;

import org.eclipse.chemclipse.chromatogram.xxd.calculator.supplier.amdiscalri.ui.internal.provider.CalibrationFileEditorSupport;
import org.eclipse.chemclipse.chromatogram.xxd.calculator.supplier.amdiscalri.ui.wizards.WizardCreateRetentionIndexFile;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.support.ui.workbench.Perspectives;
import org.eclipse.chemclipse.ux.extension.ui.provider.ISupplierFileEditorSupport;
import org.eclipse.e4.core.contexts.Active;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.di.annotations.CanExecute;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.swt.widgets.Shell;

public class CreateRetentionIndexFileHandler {

	private static final Logger logger = Logger.getLogger(CreateRetentionIndexFileHandler.class);

	@CanExecute
	public boolean canExecute(IEclipseContext context) {

		return Perspectives.isActive(context, Perspectives.DATA_ANALYSIS);
	}

	@Execute
	public void execute(@Active Shell shell) {

		WizardCreateRetentionIndexFile wizard = new WizardCreateRetentionIndexFile();
		WizardDialog wizardDialog = new WizardDialog(shell, wizard);
		wizardDialog.setPageSize(WizardCreateRetentionIndexFile.PREFERRED_WIDTH, WizardCreateRetentionIndexFile.PREFERRED_HEIGHT);
		File calibrationFile;
		try {
			wizardDialog.open();
			calibrationFile = wizard.getCalibrationFile();
		} finally {
			wizard.dispose();
		}
		/*
		 * The wizard dialog is closed at this point, so the E4 part service can resolve the active window.
		 */
		if(calibrationFile != null) {
			ISupplierFileEditorSupport supplierEditorSupport = new CalibrationFileEditorSupport();
			if(!supplierEditorSupport.openEditor(calibrationFile)) {
				logger.warn("Failed to open editor.");
			}
		}
	}
}
