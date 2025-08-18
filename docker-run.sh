#!/bin/bash

# HRMS API - Docker Management Script
# Provides easy commands to manage the dockerized application

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if Docker is running
check_docker() {
    if ! docker info > /dev/null 2>&1; then
        print_error "Docker is not running. Please start Docker and try again."
        exit 1
    fi
}

# Function to build and start the application
start() {
    print_info "Starting HRMS API with Docker Compose..."
    check_docker
    
    # Build and start services
    docker-compose up --build -d
    
    print_success "Services started successfully!"
    print_info "Application will be available at: http://localhost:8080"
    print_info "Swagger UI: http://localhost:8080/swagger-ui/index.html"
    print_info "Health Check: http://localhost:8080/actuator/health"
    
    # Show logs
    print_info "Showing logs (Ctrl+C to exit)..."
    docker-compose logs -f
}

# Function to stop the application
stop() {
    print_info "Stopping HRMS API services..."
    docker-compose down
    print_success "Services stopped successfully!"
}

# Function to restart the application
restart() {
    print_info "Restarting HRMS API services..."
    docker-compose down
    docker-compose up --build -d
    print_success "Services restarted successfully!"
}

# Function to show logs
logs() {
    print_info "Showing application logs..."
    docker-compose logs -f "$@"
}

# Function to show status
status() {
    print_info "Service Status:"
    docker-compose ps
}

# Function to clean up
clean() {
    print_warning "This will remove all containers, images, and volumes related to HRMS API."
    read -p "Are you sure? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        print_info "Cleaning up..."
        docker-compose down -v --rmi all
        docker system prune -f
        print_success "Cleanup completed!"
    else
        print_info "Cleanup cancelled."
    fi
}

# Function to enter container shell
shell() {
    SERVICE=${1:-hrms-api}
    print_info "Opening shell in $SERVICE container..."
    docker-compose exec "$SERVICE" sh
}

# Function to show help
help() {
    echo "HRMS API Docker Management Script"
    echo ""
    echo "Usage: $0 [COMMAND]"
    echo ""
    echo "Commands:"
    echo "  start     Build and start all services"
    echo "  stop      Stop all services"
    echo "  restart   Restart all services"
    echo "  logs      Show application logs"
    echo "  status    Show service status"
    echo "  clean     Remove all containers, images, and volumes"
    echo "  shell     Open shell in container (default: hrms-api)"
    echo "  help      Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 start              # Start the application"
    echo "  $0 logs hrms-api      # Show API logs"
    echo "  $0 shell postgres     # Open shell in PostgreSQL container"
}

# Main script logic
case "${1:-help}" in
    start)
        start
        ;;
    stop)
        stop
        ;;
    restart)
        restart
        ;;
    logs)
        shift
        logs "$@"
        ;;
    status)
        status
        ;;
    clean)
        clean
        ;;
    shell)
        shift
        shell "$@"
        ;;
    help|--help|-h)
        help
        ;;
    *)
        print_error "Unknown command: $1"
        help
        exit 1
        ;;
esac
