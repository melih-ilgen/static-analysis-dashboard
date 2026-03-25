CREATE SCHEMA IF NOT EXISTS analysis;

CREATE TABLE IF NOT EXISTS analysis.report
(
    id                  SERIAL       NOT NULL,
    origin_report_file  VARCHAR(255),
    tool_id             VARCHAR(255),
    tool_name           VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS analysis.issues
(
    id            SERIAL        NOT NULL,
    category      VARCHAR(255),
    column_end    INT           NOT NULL,
    column_start  INT           NOT NULL,
    description   VARCHAR(255),
    file_name     VARCHAR(255),
    fingerprint   VARCHAR(255),
    line_end      INT           NOT NULL,
    line_start    INT           NOT NULL,
    message       VARCHAR(1024),
    module_name   VARCHAR(255),
    origin        VARCHAR(255),
    origin_name   VARCHAR(255),
    package_name  VARCHAR(255),
    reference     VARCHAR(255),
    severity      VARCHAR(255),
    type          VARCHAR(255),
    report_id     INT,
    PRIMARY KEY (id),
    CONSTRAINT FKk0dfx57gfkq6nrj48qsnqd6rp
        FOREIGN KEY (report_id) REFERENCES analysis.report (id)
);

