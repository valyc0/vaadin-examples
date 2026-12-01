package io.bootify.my_app.views;

import io.bootify.my_app.service.DateTimeDemoService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "datetime-demo", layout = MainLayout.class)
@PageTitle("Demo DateTimePicker")
public class DateTimeDemoView extends VerticalLayout {

    private final DateTimeDemoService service;

    public DateTimeDemoView(DateTimeDemoService service) {
        this.service = service;
        setPadding(true);

        add(new H3("Demo data/ora: cosa arriva al service"));
        add(new Paragraph("Il service logga ogni valore ricevuto (vedi console). "
                + "Seleziona solo la data e lascia vuota l'ora."));

        // 1) DateTimePicker standard
        DateTimePicker dtp = new DateTimePicker("DateTimePicker (data + ora)");
        dtp.setStep(java.time.Duration.ofHours(1)); // ore intere: 00:00 ... 23:00
        dtp.setLocale(java.util.Locale.ITALY); // formato 24h
        // scelta la data con ora vuota, imposta 00:00 (nessuna API Java: si usa JS sui picker interni)
        dtp.addAttachListener(e -> dtp.getElement().executeJs(
                "const dp = this.__datePicker, tp = this.__timePicker;"
                + "dp.addEventListener('value-changed', ev => {"
                + "  if (ev.detail.value && !tp.value) tp.value = '00:00';"
                + "});"));
        Span out1 = new Span();
        Button send1 = new Button("Invia al service",
                e -> out1.setText(service.receiveDateTime(dtp.getValue())));
        add(dtp, new HorizontalLayout(Alignment.CENTER, send1, out1));

        // 2) DatePicker + TimePicker, ora opzionale
        DatePicker date = new DatePicker("Data");
        TimePicker time = new TimePicker("Ora (opzionale)");
        time.setClearButtonVisible(true);
        time.setStep(java.time.Duration.ofHours(1)); // 00:00, 01:00 ... 23:00
        time.setLocale(java.util.Locale.ITALY); // formato 24h
        time.setMin(java.time.LocalTime.of(0, 0));
        time.setMax(java.time.LocalTime.of(23, 0));
        // se scelgo la data e l'ora e' vuota, metto un'ora di default
        date.addValueChangeListener(e -> {
            if (e.getValue() != null && time.isEmpty()) {
                time.setValue(java.time.LocalTime.MIDNIGHT);
            }
        });
        Span out2 = new Span();
        Button send2 = new Button("Invia al service",
                e -> out2.setText(service.receiveDateAndOptionalTime(date.getValue(), time.getValue())));
        add(new HorizontalLayout(Alignment.END, date, time, send2), out2);

        // 3) Intervallo Da / A: "A" deve essere successivo a "Da"
        DateTimePicker from = newHourlyPicker("Da");
        DateTimePicker to = newHourlyPicker("A");
        add(new Paragraph("Intervallo: \"A\" deve essere successiva a \"Da\"."));
        Span out3 = new Span();
        Runnable check = () -> {
            java.time.LocalDateTime f = from.getValue();
            java.time.LocalDateTime t = to.getValue();
            to.setMin(f); // il picker blocca le date precedenti a "Da"
            boolean bad = f != null && t != null && !t.isAfter(f);
            to.setInvalid(bad);
            to.setErrorMessage("\"A\" deve essere successiva a \"Da\"");
        };
        from.addValueChangeListener(e -> check.run());
        to.addValueChangeListener(e -> check.run());
        Button send3 = new Button("Verifica", e -> {
            check.run();
            if (from.getValue() == null || to.getValue() == null) {
                out3.setText("Compila Da e A");
            } else if (!to.getValue().isAfter(from.getValue())) {
                out3.setText("Intervallo non valido");
            } else {
                out3.setText("OK: " + from.getValue() + " -> " + to.getValue());
            }
        });
        add(new HorizontalLayout(Alignment.END, from, to, send3), out3);
    }

    /** DateTimePicker a ore intere, 24h, con ora 00:00 di default alla scelta della data. */
    private static DateTimePicker newHourlyPicker(String label) {
        DateTimePicker p = new DateTimePicker(label);
        p.setStep(java.time.Duration.ofHours(1));
        p.setLocale(java.util.Locale.ITALY);
        p.addAttachListener(e -> p.getElement().executeJs(
                "const dp = this.__datePicker, tp = this.__timePicker;"
                + "dp.addEventListener('value-changed', ev => {"
                + "  if (ev.detail.value && !tp.value) tp.value = '00:00';"
                + "});"));
        return p;
    }
}
