/*******************************************************************************
 * Copyright (c) 2017, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.support.ui.workbench;

import org.eclipse.core.runtime.ServiceCaller;
import org.eclipse.e4.ui.css.swt.theme.ITheme;
import org.eclipse.e4.ui.css.swt.theme.IThemeEngine;
import org.eclipse.e4.ui.workbench.IWorkbench;

@SuppressWarnings("restriction")
public class PreferencesSupport {

	private static final ServiceCaller<IWorkbench> WORKBENCH = new ServiceCaller<>(PreferencesSupport.class, IWorkbench.class);

	public static boolean isDarkTheme() {

		return WORKBENCH.current() //
				.map(workbench -> workbench.getApplication().getContext().get(IThemeEngine.class)) //
				.map(IThemeEngine::getActiveTheme) //
				.map(ITheme::isDark) //
				.orElse(false);
	}
}
