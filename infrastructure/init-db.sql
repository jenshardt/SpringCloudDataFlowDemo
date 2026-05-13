-- =============================================================================
-- Initialisierung der Demo-Datenbanken
-- Wird beim ersten Start von PostgreSQL automatisch ausgeführt
-- =============================================================================

-- Separate Datenbank für Anwendungsdaten (Bestellungen, Status, etc.)
CREATE DATABASE orderdb;

-- Rechte vergeben
GRANT ALL PRIVILEGES ON DATABASE orderdb TO scdf;
