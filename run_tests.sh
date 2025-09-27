#!/bin/bash

# HelloBooks Automation Test Execution Script
# This script provides various options for running the test suite

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Default values
BROWSER="chrome"
HEADLESS="false"
PARALLEL="true"
THREAD_COUNT="3"
SUITE="all"
REPORT="allure"

# Function to print colored output
print_status() {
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

# Function to show usage
show_usage() {
    echo "HelloBooks Automation Test Execution Script"
    echo ""
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Options:"
    echo "  -b, --browser BROWSER     Browser to use (chrome, firefox, edge) [default: chrome]"
    echo "  -h, --headless           Run in headless mode [default: false]"
    echo "  -s, --suite SUITE        Test suite to run (smoke, login, signup, security, all) [default: all]"
    echo "  -p, --parallel           Run tests in parallel [default: true]"
    echo "  -t, --threads COUNT      Number of parallel threads [default: 3]"
    echo "  -r, --report TYPE        Report type (allure, surefire, both) [default: allure]"
    echo "  -c, --clean              Clean target directory before running"
    echo "  -d, --debug              Enable debug mode"
    echo "  --help                   Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0                                    # Run all tests with default settings"
    echo "  $0 -b firefox -h                     # Run all tests in Firefox headless mode"
    echo "  $0 -s smoke -r both                  # Run smoke tests and generate both reports"
    echo "  $0 -s login -p false                 # Run login tests sequentially"
    echo "  $0 -c -d                             # Clean and run with debug mode"
}

# Function to check prerequisites
check_prerequisites() {
    print_status "Checking prerequisites..."
    
    # Check Java
    if ! command -v java &> /dev/null; then
        print_error "Java is not installed or not in PATH"
        exit 1
    fi
    
    # Check Maven
    if ! command -v mvn &> /dev/null; then
        print_error "Maven is not installed or not in PATH"
        exit 1
    fi
    
    # Check .env file
    if [ ! -f ".env" ]; then
        print_warning ".env file not found, using default configuration"
        if [ -f "env.example" ]; then
            cp env.example .env
            print_status "Created .env file from env.example"
        fi
    fi
    
    print_success "Prerequisites check completed"
}

# Function to clean target directory
clean_target() {
    print_status "Cleaning target directory..."
    mvn clean
    print_success "Target directory cleaned"
}

# Function to run tests
run_tests() {
    local suite_arg=""
    local parallel_arg=""
    local browser_arg=""
    local headless_arg=""
    local debug_arg=""
    
    # Set suite argument
    case $SUITE in
        "smoke")
            suite_arg="-Dtest=LoginTest,SignupTest"
            ;;
        "login")
            suite_arg="-Dtest=*Login*Test"
            ;;
        "signup")
            suite_arg="-Dtest=*Signup*Test"
            ;;
        "security")
            suite_arg="-Dtest=SecurityTest"
            ;;
        "validation")
            suite_arg="-Dtest=*ValidationTest"
            ;;
        "all")
            suite_arg=""
            ;;
        *)
            print_error "Invalid suite: $SUITE"
            exit 1
            ;;
    esac
    
    # Set parallel argument
    if [ "$PARALLEL" = "true" ]; then
        parallel_arg="-Dparallel=methods -DthreadCount=$THREAD_COUNT"
    fi
    
    # Set browser argument
    browser_arg="-DBROWSER=$BROWSER"
    
    # Set headless argument
    if [ "$HEADLESS" = "true" ]; then
        headless_arg="-DHEADLESS=true"
    fi
    
    # Set debug argument
    if [ "$DEBUG" = "true" ]; then
        debug_arg="-DDEBUG_MODE=true"
    fi
    
    print_status "Running tests with configuration:"
    print_status "  Browser: $BROWSER"
    print_status "  Headless: $HEADLESS"
    print_status "  Suite: $SUITE"
    print_status "  Parallel: $PARALLEL"
    print_status "  Threads: $THREAD_COUNT"
    print_status "  Debug: ${DEBUG:-false}"
    
    # Run tests
    mvn test $suite_arg $parallel_arg $browser_arg $headless_arg $debug_arg
    
    if [ $? -eq 0 ]; then
        print_success "Tests completed successfully"
    else
        print_error "Tests failed"
        exit 1
    fi
}

# Function to generate reports
generate_reports() {
    print_status "Generating reports..."
    
    case $REPORT in
        "allure")
            mvn allure:report
            print_success "Allure report generated: target/site/allure-maven-plugin/index.html"
            ;;
        "surefire")
            print_success "Surefire report available: target/surefire-reports/index.html"
            ;;
        "both")
            mvn allure:report
            print_success "Allure report generated: target/site/allure-maven-plugin/index.html"
            print_success "Surefire report available: target/surefire-reports/index.html"
            ;;
        *)
            print_error "Invalid report type: $REPORT"
            exit 1
            ;;
    esac
}

# Function to open reports
open_reports() {
    if [ "$REPORT" = "allure" ] || [ "$REPORT" = "both" ]; then
        print_status "Opening Allure report..."
        if command -v xdg-open &> /dev/null; then
            xdg-open target/site/allure-maven-plugin/index.html
        elif command -v open &> /dev/null; then
            open target/site/allure-maven-plugin/index.html
        else
            print_warning "Could not open report automatically. Please open: target/site/allure-maven-plugin/index.html"
        fi
    fi
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        -b|--browser)
            BROWSER="$2"
            shift 2
            ;;
        -h|--headless)
            HEADLESS="true"
            shift
            ;;
        -s|--suite)
            SUITE="$2"
            shift 2
            ;;
        -p|--parallel)
            PARALLEL="true"
            shift
            ;;
        -t|--threads)
            THREAD_COUNT="$2"
            shift 2
            ;;
        -r|--report)
            REPORT="$2"
            shift 2
            ;;
        -c|--clean)
            CLEAN="true"
            shift
            ;;
        -d|--debug)
            DEBUG="true"
            shift
            ;;
        --help)
            show_usage
            exit 0
            ;;
        *)
            print_error "Unknown option: $1"
            show_usage
            exit 1
            ;;
    esac
done

# Main execution
main() {
    print_status "Starting HelloBooks Automation Test Execution"
    print_status "=============================================="
    
    # Check prerequisites
    check_prerequisites
    
    # Clean if requested
    if [ "$CLEAN" = "true" ]; then
        clean_target
    fi
    
    # Run tests
    run_tests
    
    # Generate reports
    generate_reports
    
    # Open reports
    open_reports
    
    print_success "Test execution completed successfully!"
    print_status "Check the reports for detailed results"
}

# Run main function
main "$@"
