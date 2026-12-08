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
 * Matthias Mailänder - open all chromatogram detector types at once
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.handlers;

import org.eclipse.chemclipse.model.types.DataType;
import org.eclipse.chemclipse.support.ui.workbench.Perspectives;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.chemclipse.ux.extension.xxd.ui.preferences.PreferenceSupplier;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.di.annotations.CanExecute;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.e4.ui.services.IServiceConstants;
import org.eclipse.swt.widgets.Shell;

import jakarta.inject.Named;

public class OpenChromatogramHandler extends AbstractOpenFilesHandler {

	private static final DataType[] DATA_TYPES = { //
			DataType.MSD, //
			DataType.CSD, //
			DataType.WSD, //
			DataType.VSD, //
			DataType.FSD, //
			DataType.DSD //
	};

	@CanExecute
	public boolean canExecute(IEclipseContext context) {

		return Perspectives.isActive(context, Perspectives.DATA_ANALYSIS, Perspectives.HPLC_DAD);
	}

	@Execute
	public void execute(@Named(IServiceConstants.ACTIVE_SHELL) Shell shell) {

		openFiles(shell, PreferenceSupplier.P_FILTER_PATH_CHROMATOGRAM, ExtensionMessages.openChromatogramFiles, DATA_TYPES);
	}
}
