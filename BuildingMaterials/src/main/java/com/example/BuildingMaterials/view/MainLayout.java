package com.example.BuildingMaterials.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class MainLayout extends AppLayout
        implements AfterNavigationObserver {

    private Tabs tabs;
    private final Map<Tab, RouterLink> tabLinks = new LinkedHashMap<>();

    public MainLayout() {
        createHeader();
        createTabs();
    }

    // ===== HEADER =====
    private void createHeader() {
        Span logo = new Span("🧱 Строительные материалы");
        logo.getStyle()
                .set("font-weight", "bold")
                .set("font-size", "var(--lumo-font-size-l)");

        HorizontalLayout header = new HorizontalLayout(logo);
        header.setWidthFull();
        header.setPadding(true);

        addToNavbar(header);
    }

    // ===== TABS =====
    private void createTabs() {
        tabs = new Tabs();
        tabs.setWidthFull();

        // 🔴 КЛЮЧЕВОЕ МЕСТО
        tabs.setAutoselect(false);

        addTab("📈 Аналитика", DashboardView.class);
        addTab("🧱 Материалы", MaterialView.class);
        addTab("📦 Категории", CategoryView.class);
        addTab("🏭 Поставщики", SupplierView.class);
        addTab("🏬 Склады", WarehouseView.class);
        addTab("🚚 Поставки", SupplyView.class);

        addToNavbar(tabs);
    }

    private void addTab(String text, Class<? extends Component> view) {
        RouterLink link = new RouterLink(text, view);
        link.setHighlightCondition(HighlightConditions.sameLocation());

        Tab tab = new Tab(link);
        tabLinks.put(tab, link);

        tabs.add(tab);
    }

    // ===== FIX АКТИВНОЙ ВКЛАДКИ =====
    @Override
    public void afterNavigation(AfterNavigationEvent event) {

        UI.getCurrent().access(() -> {

            String currentPath = event.getLocation().getPath();

            tabLinks.forEach((tab, link) -> {
                String linkPath = link.getHref();

                if (currentPath.equals(linkPath)
                        || (currentPath.isEmpty() && linkPath.isEmpty())) {
                    tabs.setSelectedTab(tab);
                }
            });
        });
    }
}
