import Deepl_properties from "./Deepl_properties";

Object.assign(Deepl_properties, {
  TranslationDeepl_description: "Übersetzung mit DeepL und Abnahme",
  TranslationDeepl_displayName: "Übersetzung mit DeepL und Abnahme",
  TranslationDeeplDirect_displayName: "Direkte AI Übersetzung mit DeepL",
  TranslationDeeplDirect_description: "Direkte AI Übersetzung mit DeepL",
  TranslationDeepl_task_SendToTranslationService_displayName: "Warten auf Übersetzungsservice",
  TranslationDeepl_task_Review_displayName: "Überprüfung",
  TranslationDeepl_field_createProject_label: "Projekt erstellen",
  TranslationDeepl_field_createProject_tooltip: "Erstellt ein Projekt, mit allen geänderten Inhalten, wenn der Workflow beendet ist",
  TranslationDeepl_state_rollbackTranslation_displayName: "Änderungen ablehnen",
  TranslationDeepl_state_finishTranslation_displayName: "Übersetzung abschließen",
  SUCCESS_singular_text: "Das Übersetzungsergebnis wurde erfolgreich importiert.",
  SUCCESS_plural_text: "Die Übersetzungsergebnisse wurden erfolgreich importiert.",
  ERROR_singular_text: "Ein Contentitem kann nicht übersetzt werden, weil die Sprache von Deepl nicht unterstützt wird.",
  ERROR_plural_text: "Verschiedene Contentitems können nicht übersetzt werden, weil die Sprache von Deepl nicht unterstützt wird.",
  WARN_target_singular_text: "Deaktivieren Sie das Kontrollkästchen für die nicht unterstützte Übersetzung. Siehe DeepL Dokumentation für weitere Informationen.",
  WARN_target_plural_text:"Deaktivieren Sie die Kontrollkästchen für die nicht unterstützten Übersetzungen. Siehe DeepL Dokumentation für weitere Informationen.",
} satisfies Partial<Deepl_properties>);
