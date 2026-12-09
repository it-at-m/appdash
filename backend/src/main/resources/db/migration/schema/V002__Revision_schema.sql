CREATE TABLE revision_event (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    timestamp_created TIMESTAMPTZ NOT NULL,
    target_type TEXT NOT NULL,
    entity_id BIGINT NOT NULL,
    revision_type TEXT NOT NULL,
    username TEXT NOT NULL,
    changes JSONB NOT NULL
);

CREATE INDEX idx_revision_event_target_entity_id ON revision_event(target_type, entity_id, id DESC);
