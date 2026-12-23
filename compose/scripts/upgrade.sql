BEGIN;
ALTER TABLE machines ADD COLUMN IF NOT EXISTS archived boolean NOT NULL DEFAULT false;
ALTER TABLE stages ADD COLUMN IF NOT EXISTS base_hours integer;
ALTER TABLE stages ADD COLUMN IF NOT EXISTS extra_employees integer NOT NULL DEFAULT 0;
UPDATE stages SET base_hours = duration_hours WHERE base_hours IS NULL;
CREATE TABLE IF NOT EXISTS reserve_history (
                                               machine_id INTEGER NOT NULL REFERENCES machines(id) ON DELETE CASCADE,
    entered_at TIMESTAMPTZ NOT NULL,
    left_at TIMESTAMPTZ NOT NULL CHECK (left_at > entered_at)
    );
CREATE INDEX IF NOT EXISTS idx_reserve_period ON reserve_history(machine_id,entered_at);
ALTER TABLE machines ADD COLUMN IF NOT EXISTS registered_at TIMESTAMPTZ;
ALTER TABLE machines ALTER COLUMN registered_at SET DEFAULT CURRENT_TIMESTAMP;
COMMIT;
