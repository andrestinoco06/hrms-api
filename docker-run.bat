@echo off
REM HRMS API - Docker Management Script for Windows
REM Provides easy commands to manage the dockerized application

setlocal enabledelayedexpansion

REM Function to print colored output
:print_info
echo [INFO] %~1
goto :eof

:print_success
echo [SUCCESS] %~1
goto :eof

:print_warning
echo [WARNING] %~1
goto :eof

:print_error
echo [ERROR] %~1
goto :eof

REM Function to check if Docker is running
:check_docker
docker info >nul 2>&1
if errorlevel 1 (
    call :print_error "Docker is not running. Please start Docker and try again."
    exit /b 1
)
goto :eof

REM Function to build and start the application
:start
call :print_info "Starting HRMS API with Docker Compose..."
call :check_docker

REM Build and start services
docker-compose up --build -d

call :print_success "Services started successfully!"
call :print_info "Application will be available at: http://localhost:8080"
call :print_info "Swagger UI: http://localhost:8080/swagger-ui/index.html"
call :print_info "Health Check: http://localhost:8080/actuator/health"

REM Show logs
call :print_info "Showing logs (Ctrl+C to exit)..."
docker-compose logs -f
goto :eof

REM Function to stop the application
:stop
call :print_info "Stopping HRMS API services..."
docker-compose down
call :print_success "Services stopped successfully!"
goto :eof

REM Function to restart the application
:restart
call :print_info "Restarting HRMS API services..."
docker-compose down
docker-compose up --build -d
call :print_success "Services restarted successfully!"
goto :eof

REM Function to show logs
:logs
call :print_info "Showing application logs..."
docker-compose logs -f %*
goto :eof

REM Function to show status
:status
call :print_info "Service Status:"
docker-compose ps
goto :eof

REM Function to clean up
:clean
call :print_warning "This will remove all containers, images, and volumes related to HRMS API."
set /p answer="Are you sure? (y/N): "
if /i "%answer%"=="y" (
    call :print_info "Cleaning up..."
    docker-compose down -v --rmi all
    docker system prune -f
    call :print_success "Cleanup completed!"
) else (
    call :print_info "Cleanup cancelled."
)
goto :eof

REM Function to enter container shell
:shell
set SERVICE=%1
if "%SERVICE%"=="" set SERVICE=hrms-api
call :print_info "Opening shell in %SERVICE% container..."
docker-compose exec %SERVICE% sh
goto :eof

REM Function to show help
:help
echo HRMS API Docker Management Script
echo.
echo Usage: %0 [COMMAND]
echo.
echo Commands:
echo   start     Build and start all services
echo   stop      Stop all services
echo   restart   Restart all services
echo   logs      Show application logs
echo   status    Show service status
echo   clean     Remove all containers, images, and volumes
echo   shell     Open shell in container (default: hrms-api)
echo   help      Show this help message
echo.
echo Examples:
echo   %0 start              # Start the application
echo   %0 logs hrms-api      # Show API logs
echo   %0 shell postgres     # Open shell in PostgreSQL container
goto :eof

REM Main script logic
if "%1"=="" goto help
if "%1"=="start" goto start
if "%1"=="stop" goto stop
if "%1"=="restart" goto restart
if "%1"=="logs" (
    shift
    goto logs
)
if "%1"=="status" goto status
if "%1"=="clean" goto clean
if "%1"=="shell" (
    shift
    goto shell
)
if "%1"=="help" goto help
if "%1"=="--help" goto help
if "%1"=="-h" goto help

call :print_error "Unknown command: %1"
goto help
