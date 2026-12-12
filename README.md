# EVENTORA – Event Ticket Booking System

> Work in Progress — Currently at **Phase 1: Project Initialization**.

## Project Overview
Eventora is a full-stack Event Ticket Booking System built with **Java 17**, **Spring Boot 3**, **PostgreSQL**, and **React + Vite + Tailwind CSS**.

## Prerequisites
- Java 17+
- Docker Desktop (for PostgreSQL via Docker Compose)
- Node.js 20+ (for React frontend in Phase 7+)
- Git

## Quick Start (Phase 1 – Database & Backend)

1. **Create your environment file:**
   ```bash
   cp .env.example .env
   ```
   Update `.env` values as needed (never commit `.env`).

2. **Start PostgreSQL with Docker Compose:**
   ```bash
   docker compose up -d
   ```

3. **Run backend connectivity test:**
   ```bash
   cd backend
   ./mvnw test
   ```
   On Windows PowerShell:
   ```powershell
   cd backend
   .\mvnw.cmd test
   ```
