.PHONY: help setup demo verify clean test

help:
	@echo "Java Spring Showcase - Makefile Commands"
	@echo "========================================="
	@echo "setup   - Install all dependencies"
	@echo "demo    - Run Spring showcase demos"
	@echo "verify  - Verify setup"
	@echo "test    - Run tests"
	@echo "clean   - Clean generated files"

setup:
	@echo "Setting up Java Spring Showcase environment..."
	pip install -r requirements.txt
	@echo "✓ Setup complete!"

demo:
	@echo "Running Java Spring Showcase demos..."
	python3 run_demos.py

verify:
	@echo "Verifying Java Spring Showcase setup..."
	python3 verify_spring.py

test:
	@echo "Running tests..."
	pytest -v
	@echo "✓ Tests complete!"

clean:
	@echo "Cleaning Java Spring Showcase..."
	find . -type d -name "__pycache__" -exec rm -rf {} + 2>/dev/null || true
	find . -type f -name "*.pyc" -delete
	@echo "✓ Cleanup complete!"
