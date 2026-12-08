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
package org.eclipse.chemclipse.rcp.app.ui.addons;

import org.eclipse.chemclipse.support.events.IPerspectiveAndViewIds;
import org.eclipse.e4.core.services.events.IEventBroker;
import org.eclipse.e4.ui.model.application.MApplication;
import org.eclipse.e4.ui.model.application.ui.advanced.MPerspective;
import org.eclipse.e4.ui.model.application.ui.advanced.MPerspectiveStack;
import org.eclipse.e4.ui.model.application.ui.basic.MWindow;
import org.eclipse.e4.ui.model.application.ui.menu.MMenu;
import org.eclipse.e4.ui.model.application.ui.menu.MMenuElement;
import org.eclipse.e4.ui.workbench.UIEvents;
import org.eclipse.e4.ui.workbench.modeling.EModelService;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.osgi.service.event.Event;

import jakarta.annotation.PostConstruct;

/**
 * Disables the View main menu in the welcome perspective.
 * The e4 renderer ignores the enabled state of a menu (only menu items are updated),
 * hence the cascade item of the menu bar is updated directly. JFace doesn't touch
 * its enabled state afterwards.
 */
public class ViewMenuAddon {

	private static final String MENU_VIEW = "org.eclipse.chemclipse.rcp.app.ui.menu.view"; //$NON-NLS-1$

	private MApplication application;
	private EModelService modelService;

	@PostConstruct
	public void postConstruct(MApplication application, EModelService modelService, IEventBroker eventBroker) {

		this.application = application;
		this.modelService = modelService;
		eventBroker.subscribe(UIEvents.UILifeCycle.APP_STARTUP_COMPLETE, _ -> update());
		eventBroker.subscribe(UIEvents.ElementContainer.TOPIC_SELECTEDELEMENT, this::handleSelectedElement);
	}

	private void handleSelectedElement(Event event) {

		if(event.getProperty(UIEvents.EventTags.ELEMENT) instanceof MPerspectiveStack) {
			update();
		}
	}

	private void update() {

		for(MWindow window : application.getChildren()) {
			MMenu mainMenu = window.getMainMenu();
			if(mainMenu == null) {
				continue;
			}

			for(MMenuElement element : mainMenu.getChildren()) {
				if(MENU_VIEW.equals(element.getElementId()) && element.getWidget() instanceof Menu menu && !menu.isDisposed()) {
					MenuItem menuItem = menu.getParentItem();
					if(menuItem != null && !menuItem.isDisposed()) {
						MPerspective perspective = modelService.getActivePerspective(window);
						menuItem.setEnabled(perspective != null && !IPerspectiveAndViewIds.PERSPECTIVE_WELCOME.equals(perspective.getElementId()));
					}
				}
			}
		}
	}
}
