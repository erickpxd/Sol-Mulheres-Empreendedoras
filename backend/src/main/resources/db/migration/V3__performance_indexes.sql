CREATE INDEX idx_enrollments_user_id
    ON enrollments (user_id);

CREATE INDEX idx_enrollments_course_id
    ON enrollments (course_id);

CREATE INDEX idx_enrollments_status
    ON enrollments (status);

CREATE INDEX idx_enrollments_data_inscricao
    ON enrollments (data_inscricao);

CREATE INDEX idx_enrollments_course_status
    ON enrollments (course_id, status);
