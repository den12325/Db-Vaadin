package com.example.BuildingMaterials.view;

import com.example.BuildingMaterials.entity.Supplier;
import com.example.BuildingMaterials.service.SupplierService;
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

@Route(value = "suppliers", layout = MainLayout.class)
@PageTitle("Поставщики")
public class SupplierView extends VerticalLayout {

    /* ================= DEPENDENCY ================= */

    private final SupplierService service;

    /* ================= UI ================= */

    private final Grid<Supplier> grid = new Grid<>();
    private ListDataProvider<Supplier> dataProvider;

    private final TextField searchField = new TextField("Поиск");
    private final ComboBox<SearchColumn> searchColumn =
            new ComboBox<>("Искать в");

    private final Button deleteSelected;

    private final Button clearFilters =
            new Button("Очистить фильтры", new Icon(VaadinIcon.CLOSE_CIRCLE));

    /* ================= CONSTRUCTOR ================= */

    public SupplierView(SupplierService service) {
        H1 title = new H1("🏭 Поставщики");
        add(title);
        this.service = service;

        configureGrid();
        configureSearch();
        configureClearButton();

        Button add = new Button("Добавить",
                e -> openDialog(new Supplier()));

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
        ID("Id"),
        NAME("Имя"),
        PHONE("Телефон"),
        EMAIL("Email");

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

        dataProvider.setFilter(supplier -> switch (searchColumn.getValue()) {
            case ALL -> contains(supplier.getId(), value)
                    || contains(supplier.getName(), value)
                    || contains(supplier.getPhone(), value)
                    || contains(supplier.getEmail(), value);
            case ID -> contains(supplier.getId(), value);
            case NAME -> contains(supplier.getName(), value);
            case PHONE -> contains(supplier.getPhone(), value);
            case EMAIL -> contains(supplier.getEmail(), value);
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

        dataProvider = new ListDataProvider<>(service.findAll());
        grid.setDataProvider(dataProvider);

        grid.addColumn(Supplier::getId)
                .setHeader("Id")
                .setSortable(true)
                .setAutoWidth(true);

        grid.addColumn(Supplier::getName)
                .setHeader("Имя")
                .setSortable(true);

        grid.addColumn(Supplier::getPhone)
                .setHeader("Телефон");

        grid.addColumn(Supplier::getEmail)
                .setHeader("Email");

        grid.addComponentColumn(supplier -> {
            Button edit = new Button(new Icon(VaadinIcon.EDIT));
            edit.getElement().setAttribute("title", "Редактировать");
            edit.addClickListener(e -> openDialog(supplier));
            return edit;
        }).setHeader("Редактировать").setAutoWidth(true);

        grid.addSelectionListener(e ->
                deleteSelected.setEnabled(
                        !e.getAllSelectedItems().isEmpty()
                )
        );
    }

    /* ================= CREATE / EDIT ================= */

    private void openDialog(Supplier supplier) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Поставщик");

        TextField name = new TextField("Имя");
        name.setWidthFull();
        name.setRequired(true);
        name.setMinLength(3);
        name.setErrorMessage("Минимум 3 символа");

        TextField phone = new TextField("Телефон");
        phone.setWidthFull();
        phone.setErrorMessage("Телефон не может быть пустым");

        TextField email = new TextField("Email");
        email.setWidthFull();

        if (supplier.getName() != null) name.setValue(supplier.getName());
        if (supplier.getPhone() != null) phone.setValue(supplier.getPhone());
        if (supplier.getEmail() != null) email.setValue(supplier.getEmail());

        Button save = new Button("Сохранить");
        Button cancel = new Button("Отмена", e -> dialog.close());
        save.setEnabled(false);

        Runnable validate = () -> {
            boolean valid =
                    !name.isEmpty()
                            && name.getValue().trim().length() >= 3;
            save.setEnabled(valid);
        };

        name.addValueChangeListener(e -> validate.run());
        validate.run();

        save.addClickListener(e -> {

            boolean valid = true;

            if (name.isEmpty() || name.getValue().trim().length() < 3) {
                name.setInvalid(true);
                valid = false;
            } else name.setInvalid(false);

            if (!valid) return;

            supplier.setName(name.getValue().trim());
            supplier.setPhone(
                    phone.isEmpty() ? null : phone.getValue().trim()
            );
            supplier.setEmail(
                    email.isEmpty() ? null : email.getValue().trim()
            );

            service.save(supplier);
            refresh();
            dialog.close();
        });
        /* ---------- LAYOUT ---------- */
        dialog.setWidth("450px");
        // Кнопки рядом
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setSpacing(true);

        // Основной вертикальный контейнер: поля сверху, кнопки снизу
        VerticalLayout mainLayout = new VerticalLayout(name, phone, email, buttonsLayout);
        mainLayout.setSpacing(true);
        mainLayout.setPadding(true);

        dialog.add(mainLayout);
        dialog.open();
    }

    /* ================= DELETE ================= */

    private void openDeleteDialog(Supplier supplier) {
        int affected = service.countAffectedRecords(supplier.getId());

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Удаление поставщика");
        dialog.setText(
                "Материалы сохранятся,\n" +
                        "supplier_id будет установлен в NULL.\n\n" +
                        "Затронуто материалов: " + affected
        );

        dialog.setConfirmText("Удалить");
        dialog.setConfirmButtonTheme("error primary");
        dialog.setCancelable(true);

        dialog.addConfirmListener(e -> {
            service.delete(supplier);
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
