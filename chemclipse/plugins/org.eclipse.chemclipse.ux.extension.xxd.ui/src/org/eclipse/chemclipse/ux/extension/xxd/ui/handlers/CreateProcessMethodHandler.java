/*******************************************************************************
 * Copyright (c) 2019, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Christoph Läubrich - initial API and implementation
 * Philip Wenig - refactoring shortcuts
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.handlers;

import java.io.File;

import org.eclipse.chemclipse.converter.methods.MethodConverter;
import org.eclipse.chemclipse.model.types.DataType;
import org.eclipse.chemclipse.processing.DataCategoryGroup;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.processing.methods.ProcessMethod;
import org.eclipse.chemclipse.support.ui.workbench.Perspectives;
import org.eclipse.chemclipse.ux.extension.xxd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.chemclipse.ux.extension.xxd.ui.part.support.SupplierEditorSupport;
import org.eclipse.chemclipse.ux.extension.xxd.ui.wizards.DataTypeTypeSelectionWizard;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.di.annotations.CanExecute;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.e4.ui.services.IServiceConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Shell;

import jakarta.inject.Named;

public class CreateProcessMethodHandler {

	@CanExecute
	public boolean canExecute(IEclipseContext context) {

		return Perspectives.isActive(context, Perspectives.DATA_ANALYSIS);
	}

	@Execute
	public void execute(@Named(IServiceConstants.ACTIVE_SHELL) Shell shell) {

		DataCategoryGroup dataCategoryGroup = DataTypeTypeSelectionWizard.open(shell, ExtensionMessages.chooseDesiredCategoriesToCreateNewMethod, Activator.getDefault().getPreferenceStore());
		if(dataCategoryGroup != null) {
			/*
			 * File
			 */
			FileDialog fileDialog = new FileDialog(shell, SWT.SAVE);
			fileDialog.setOverwrite(true);
			fileDialog.setText(ExtensionMessages.processMethod);
			fileDialog.setFilterExtensions(MethodConverter.getFilterExtensions());
			fileDialog.setFilterNames(MethodConverter.getFilterNames());
			fileDialog.setFileName(MethodConverter.getFileName());
			fileDialog.setFilterPath(MethodConverter.getUserMethodDirectory().getAbsolutePath());

			String pathname = fileDialog.open();
			if(pathname != null) {
				File file = new File(pathname);
				IProcessingInfo<?> processingInfo = MethodConverter.convert(file, new ProcessMethod(dataCategoryGroup.getDataCategories()), MethodConverter.DEFAULT_METHOD_CONVERTER_ID, new NullProgressMonitor());
				if(!processingInfo.hasErrorMessages()) {
					SupplierEditorSupport supplierEditorSupport = new SupplierEditorSupport(DataType.MTH, () -> Activator.getDefault().getEclipseContext());
					supplierEditorSupport.openEditor(file, false);
				}
			}
		}
	}
}
