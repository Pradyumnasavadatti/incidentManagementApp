CREATE INDEX idx_incidents_assignee_updated
ON incidents (assignee, updated_at DESC, id);

CREATE INDEX idx_incidents_created_by_updated
ON incidents (created_by, updated_at DESC, id);

CREATE INDEX idx_incidents_updated_id
ON incidents (updated_at DESC, id);