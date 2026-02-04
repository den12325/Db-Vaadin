package com.example.BuildingMaterials.view;

import com.example.BuildingMaterials.entity.Warehouse;
import com.example.BuildingMaterials.service.WarehouseService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "warehouses", layout = MainLayout.class)
@PageTitle("Склады")
public class WarehouseView extends VerticalLayout {

    /* ================= SERVICE ================= */

    private final WarehouseService service;

    /* ================= UI ================= */

    private final Grid<Warehouse> grid = new Grid<>();
    private ListDataProvider<Warehouse> dataProvider;

    private final TextField searchField = new TextField("Поиск");
    private final ComboBox<SearchColumn> searchColumn =
            new ComboBox<>("Искать в");

    private final Button deleteSelected;

    private final Button clearFilters =
            new Button("Очистить фильтры", new Icon(VaadinIcon.CLOSE_CIRCLE));

    /* ================= CONSTRUCTOR ================= */

    public WarehouseView(WarehouseService service) {
        H1 title = new H1("🏬 Склады");
        add(title);
        this.service = service;

        configureGrid();
        configureSearch();
        configureClearButton();

        Button add = new Button("Добавить",
                e -> openDialog(new Warehouse()));

        deleteSelected = new Button("Удалить выбранное", e ->
                grid.getSelectedItems().stream()
                        .findFirst()
                        .ifPresent(this::openDeleteDialog)
        );
        deleteSelected.getThemeNames().add("error");
        deleteSelected.setEnabled(false);

        add(
                new HorizontalLayout(searchColumn, searchField),
                new HorizontalLayout(add, deleteSelected, clearFilters),
                grid
        );

        setSizeFull();
    }

    /* ================= SEARCH ================= */

    private enum SearchColumn {
        ALL("Все"),
        NAME("Название"),
        ADDRESS("Адрес");

        private final String label;

        SearchColumn(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private void configureSearch() {
        searchField.setPlaceholder("Введите текст...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.EAGER);

        searchColumn.setItems(SearchColumn.values());
        searchColumn.setValue(SearchColumn.ALL);
        searchColumn.setWidth("180px");

        searchField.addValueChangeListener(e -> applyFilter());
        searchColumn.addValueChangeListener(e -> applyFilter());
    }

    private void applyFilter() {
        String text = searchField.getValue();

        if (text == null || text.isBlank()) {
            dataProvider.clearFilters();
            return;
        }

        String value = text.toLowerCase();

        dataProvider.setFilter(w -> switch (searchColumn.getValue()) {
            case ALL -> contains(w.getName(), value)
                    || contains(w.getAddress(), value);

            case NAME -> contains(w.getName(), value);
            case ADDRESS -> contains(w.getAddress(), value);
        });
    }

    private boolean contains(String field, String value) {
        return field != null && field.toLowerCase().contains(value);
    }

    private void configureClearButton() {
        clearFilters.addClickListener(e -> clearFilters());
        clearFilters.getElement().setAttribute("title", "Сбросить фильтры");
    }

    private void clearFilters() {
        searchField.clear();                 // очищаем текст
        searchColumn.setValue(SearchColumn.ALL); // сбрасываем колонку
        dataProvider.clearFilters();          // убираем фильтры
        grid.deselectAll();                   // опционально
    }

    /* ================= GRID ================= */

    private void configureGrid() {
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);

        dataProvider = new ListDataProvider<>(service.findAll());
        grid.setDataProvider(dataProvider);

        grid.addColumn(Warehouse::getId)
                .setHeader("ID")
                .setSortable(true)
                .setAutoWidth(true);

        grid.addColumn(Warehouse::getName)
                .setHeader("Название")
                .setSortable(true);

        grid.addColumn(Warehouse::getAddress)
                .setHeader("Адрес");

        grid.addComponentColumn(w -> {
            Button edit = new Button(new Icon(VaadinIcon.EDIT));
            edit.getElement().setAttribute("title", "Редактировать");
            edit.addClickListener(e -> openDialog(w));
            return edit;
        }).setHeader("Редактировать").setAutoWidth(true);

        grid.addSelectionListener(e ->
                deleteSelected.setEnabled(
                        !e.getAllSelectedItems().isEmpty()
                )
        );
    }

    /* ================= CREATE / EDIT ================= */

    private void openDialog(Warehouse warehouse) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Склад");

        TextField name = new TextField("Название");
        name.setWidthFull();

        TextField address = new TextField("Адрес");
        address.setWidthFull();

        name.setRequired(true);
        address.setRequired(true);

        if (warehouse.getName() != null)
            name.setValue(warehouse.getName());
        if (warehouse.getAddress() != null)
            address.setValue(warehouse.getAddress());

        Button save = new Button("Сохранить");
        Button cancel = new Button("Отмена", e -> dialog.close());
        save.setEnabled(false);

        Runnable validate = () -> {
            boolean valid =
                    !name.isEmpty() &&
                            !address.isEmpty();
            save.setEnabled(valid);
        };

        name.addValueChangeListener(e -> validate.run());
        address.addValueChangeListener(e -> validate.run());
        validate.run();

        save.addClickListener(e -> {
            warehouse.setName(name.getValue());
            warehouse.setAddress(address.getValue());

            service.save(warehouse);
            refresh();
            dialog.close();
        });
        /* ---------- LAYOUT ---------- */
        dialog.setWidth("450px");
        // Кнопки рядом
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setSpacing(true);

        // Основной вертикальный контейнер: поля сверху, кнопки снизу
        VerticalLayout mainLayout = new VerticalLayout(name, address, buttonsLayout);
        mainLayout.setSpacing(true);
        mainLayout.setPadding(true);

        dialog.add(mainLayout);
        dialog.open();
        dialog.open();
    }

    /* ================= DELETE ================= */

    private void openDeleteDialog(Warehouse warehouse) {
        int affected = service.countAffectedRecords(warehouse.getId());

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Удаление склада");
        dialog.setText(
                "Связанные поставки сохранятся, warehouse_id будет установлен в NULL.\n\n" +
                        "Количество затронутых поставок: " + affected
        );

        dialog.setConfirmText("Удалить");
        dialog.setConfirmButtonTheme("error primary");
        dialog.setCancelable(true);

        dialog.addConfirmListener(e -> {
            service.delete(warehouse);
            refresh();
            grid.deselectAll();
            deleteSelected.setEnabled(false);
        });

        dialog.open();
    }

    /* ================= REFRESH ================= */

    private void refresh() {
        dataProvider.getItems().clear();
        dataProvider.getItems().addAll(service.findAll());
        dataProvider.refreshAll();
        applyFilter();
    }
}
