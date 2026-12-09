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
import org.eclipse.e4.ui.css.swt.theme.IThemeManager;
import org.eclipse.swt.widgets.Display;

@SuppressWarnings("restriction")
public class PreferencesSupport {

	private static final ServiceCaller<IThemeManager> THEME_MANAGER = new ServiceCaller<>(PreferencesSupport.class, IThemeManager.class);

	public static boolean isDarkTheme() {

		Display display = Display.getCurrent();
		if(display == null) {
			return false;
		}
		return THEME_MANAGER.current() //
				.map(themeManager -> themeManager.getEngineForDisplay(display)) //
				.map(IThemeEngine::getActiveTheme) //
				.map(ITheme::isDark) //
				.orElse(false);
	}
}
