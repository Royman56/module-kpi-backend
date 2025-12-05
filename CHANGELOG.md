# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]
- 

## [1.0.0] - 2025-07-17

### Added
- Initial scaffolding and project setup (2024-10-02).
- JPA integration and category endpoints (2024-11-19).
- Unit tests for JPA (2024-11-26).
- Configuration endpoints (2024-12-06).
- CI/CD templates (2024-12-11).
- Pagination and Plausible data endpoints (2024-12-17).
- Endpoints for updating and fetching configurations (2025-02-05).
- Encryption features (2025-02-12).
- Scheduler for saving metrics in DB and Plausible queries (2025-02-26).
- FTP server integration for saving files (2025-04-02).
- New CSV format for exported files (2025-04-22).
- README.md documentation (2025-04-22).

### Changed
- Refactored scaffolding and added kpi-controller (2024-11-13).
- Modified response format to JSON (2025-02-13).
- Updated DB version (2025-02-05).
- Refactored scheduler for page_view and conversion_rate segregation (2025-03-27).
- Updated metrics export in `application.yaml` (2025-05-21 to 2025-05-26).

### Fixed
- Fixed pipeline issues (2025-02-12).
- Fixed crypto library (2025-03-12).
- Fixed SonarQube issues (2025-05-01 to 2025-05-05).
- Fixed tests and SonarQube issues (2025-07-09 to 2025-07-14).
- Rolled back FtpClient library and updated dependencies (2025-07-17).