/*******************************************************************************
 * Copyright (c) 2012, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Matthias Mailänder - disable in the welcome perspective
 *******************************************************************************/
package org.eclipse.chemclipse.rcp.app.ui.handlers;

import org.eclipse.chemclipse.rcp.app.ui.dialogs.SelectViewDialog;
import org.eclipse.chemclipse.support.events.IPerspectiveAndViewIds;
import org.eclipse.chemclipse.support.ui.workbench.Perspectives;
import org.eclipse.e4.core.contexts.ContextInjectionFactory;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.di.annotations.CanExecute;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.e4.ui.model.application.ui.basic.MWindow;

public class SelectViewHandler {

	@CanExecute
	public boolean canExecute(IEclipseContext context) {

		return !Perspectives.isActive(context, IPerspectiveAndViewIds.PERSPECTIVE_WELCOME);
	}

	@Execute
	public void execute(MWindow window) {

		SelectViewDialog selectViewDialog = ContextInjectionFactory.make(SelectViewDialog.class, window.getContext());
		selectViewDialog.open();
	}
}
