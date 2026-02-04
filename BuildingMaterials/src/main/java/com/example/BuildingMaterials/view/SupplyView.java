package com.example.BuildingMaterials.view;

import com.example.BuildingMaterials.entity.Material;
import com.example.BuildingMaterials.entity.Supply;
import com.example.BuildingMaterials.entity.Warehouse;
import com.example.BuildingMaterials.service.MaterialService;
import com.example.BuildingMaterials.service.SupplyService;
import com.example.BuildingMaterials.service.WarehouseService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Optional;

@Route(value = "supplies", layout = MainLayout.class)
@PageTitle("Поставки")
public class SupplyView extends VerticalLayout {

    /* ================= DEPENDENCIES ================= */

    private final SupplyService supplyService;
    private final MaterialService materialService;
    private final WarehouseService warehouseService;

    /* ================= UI ================= */

    private final Grid<Supply> grid = new Grid<>();
    private ListDataProvider<Supply> dataProvider;

    private final TextField searchField = new TextField("Поиск");
    private final ComboBox<SearchColumn> searchColumn =
            new ComboBox<>("Искать в");

    private final Button deleteSelected;

    private final Button clearFilters =
            new Button("Очистить фильтры", new Icon(VaadinIcon.CLOSE_CIRCLE));

    /* ================= CONSTRUCTOR ================= */

    public SupplyView(SupplyService supplyService,
                      MaterialService materialService,
                      WarehouseService warehouseService) {
        H1 title = new H1("🚚 Поставки");
        add(title);

        this.supplyService = supplyService;
        this.materialService = materialService;
        this.warehouseService = warehouseService;

        configureGrid();
        configureSearch();
        configureClearButton();

        Button add = new Button("Добавить",
                e -> openDialog(new Supply()));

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
        MATERIAL("Материал"),
        WAREHOUSE("Склад"),
        DATE("Дата"),
        AMOUNT("Количество");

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

        dataProvider.setFilter(supply -> switch (searchColumn.getValue()) {
            case ALL -> contains(
                    Optional.ofNullable(supply.getMaterial())
                            .map(Material::getName)
                            .orElse(null),
                    value
            )
                    || contains(
                    Optional.ofNullable(supply.getWarehouse())
                            .map(Warehouse::getName)
                            .orElse(null),
                    value
            )
                    || contains(supply.getSupplyDate(), value)
                    || contains(supply.getAmount(), value);

            case MATERIAL -> contains(
                    Optional.ofNullable(supply.getMaterial())
                            .map(Material::getName)
                            .orElse(null),
                    value
            );

            case WAREHOUSE -> contains(
                    Optional.ofNullable(supply.getWarehouse())
                            .map(Warehouse::getName)
                            .orElse(null),
                    value
            );

            case DATE -> contains(supply.getSupplyDate(), value);

            case AMOUNT -> contains(supply.getAmount(), value);
        });
    }

    private boolean contains(Object field, String value) {
        return field != null &&
                field.toString().toLowerCase().contains(value);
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

        dataProvider = new ListDataProvider<>(supplyService.findAll());
        grid.setDataProvider(dataProvider);

        grid.addColumn(supply ->
                supply.getMaterial() != null
                        ? supply.getMaterial().getName()
                        : "Не указан"
        ).setHeader("Материал")
                .setSortable(true);

        grid.addColumn(supply ->
                supply.getWarehouse() != null
                        ? supply.getWarehouse().getName()
                        : "Не указан"
        ).setHeader("Склад")
                .setSortable(true);

        grid.addColumn(Supply::getSupplyDate)
                .setHeader("Дата")
                .setSortable(true);

        grid.addColumn(Supply::getAmount)
                .setHeader("Количество")
                .setSortable(true);

        grid.addComponentColumn(supply -> {
            Button edit = new Button(new Icon(VaadinIcon.EDIT));
            edit.getElement().setAttribute("title", "Редактировать");
            edit.addClickListener(e -> openDialog(supply));
            return edit;
        }).setHeader("Редактировать").setAutoWidth(true);

        grid.addSelectionListener(e ->
                deleteSelected.setEnabled(
                        !e.getAllSelectedItems().isEmpty()
                )
        );
    }

    /* ================= CREATE / EDIT ================= */

    private void openDialog(Supply supply) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Поставка");

        ComboBox<Material> materialBox = new ComboBox<>("Материал");
        materialBox.setWidthFull();
        materialBox.setItems(materialService.findAll());
        materialBox.setItemLabelGenerator(Material::getName);

        ComboBox<Warehouse> warehouseBox = new ComboBox<>("Склад");
        warehouseBox.setWidthFull();
        warehouseBox.setItems(warehouseService.findAll());
        warehouseBox.setItemLabelGenerator(Warehouse::getName);

        DatePicker datePicker = new DatePicker("Дата поставки");
        datePicker.setWidthFull();

        NumberField amountBox = new NumberField("Количество");
        amountBox.setWidthFull();
        amountBox.setMin(0);                     // минимальное значение
        amountBox.setStep(1);                    // шаг изменения при стрелках
        amountBox.setValue(supply.getAmount() != null ? supply.getAmount().doubleValue() : null);

        if (supply.getMaterial() != null)
            materialBox.setValue(supply.getMaterial());
        if (supply.getWarehouse() != null)
            warehouseBox.setValue(supply.getWarehouse());
        if (supply.getSupplyDate() != null)
            datePicker.setValue(supply.getSupplyDate());
        if (supply.getAmount() != null)
            amountBox.setValue(Double.valueOf(supply.getAmount()));

        Button save = new Button("Сохранить");
        Button cancel = new Button("Отмена", e -> dialog.close());
        save.setEnabled(false);

        Runnable validate = () -> {
            boolean valid =
                    materialBox.getValue() != null
                            && warehouseBox.getValue() != null
                            && datePicker.getValue() != null
                            && amountBox.getValue() != null;
            save.setEnabled(valid);
        };

        materialBox.addValueChangeListener(e -> validate.run());
        warehouseBox.addValueChangeListener(e -> validate.run());
        datePicker.addValueChangeListener(e -> validate.run());
        amountBox.addValueChangeListener(e -> validate.run());
        validate.run();

        save.addClickListener(e -> {

            supply.setMaterial(materialBox.getValue());
            supply.setWarehouse(warehouseBox.getValue());
            supply.setSupplyDate(datePicker.getValue());
            Double val = amountBox.getValue();
            supply.setAmount(val != null ? val.intValue() : null);

            supplyService.save(supply);
            refresh();
            dialog.close();
        });
        /* ---------- LAYOUT ---------- */
        dialog.setWidth("450px");
        // Кнопки рядом
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setSpacing(true);

        // Основной вертикальный контейнер: поля сверху, кнопки снизу
        VerticalLayout mainLayout = new VerticalLayout(materialBox, warehouseBox, datePicker, amountBox, buttonsLayout);
        mainLayout.setSpacing(true);
        mainLayout.setPadding(true);

        dialog.add(mainLayout);
        dialog.open();
    }

    /* ================= DELETE ================= */

    private void openDeleteDialog(Supply supply) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Удаление поставки");
        dialog.setText(
                "Вы действительно хотите удалить поставку?\n\n" +
                        "Материалы и склады не будут затронуты."
        );

        dialog.setConfirmText("Удалить");
        dialog.setConfirmButtonTheme("error primary");
        dialog.setCancelable(true);

        dialog.addConfirmListener(e -> {
            supplyService.delete(supply);
            refresh();
            grid.deselectAll();
            deleteSelected.setEnabled(false);
        });

        dialog.open();
    }

    /* ================= REFRESH ================= */

    private void refresh() {
        dataProvider.getItems().clear();
        dataProvider.getItems().addAll(supplyService.findAll());
        dataProvider.refreshAll();
        applyFilter();
    }
}
