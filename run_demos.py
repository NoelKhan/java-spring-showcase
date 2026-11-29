#!/usr/bin/env python3
import os
import sys
import subprocess


def clear_screen():
    print("[2J[H", end="", flush=True)  # ANSI clear screen; no shell needed


def print_header():
    print("╔══════════════════════════════════════════════════════════════╗")
    print("║             JAVA SPRING SHOWCASE - RUNNER                    ║")
    print("╚══════════════════════════════════════════════════════════════╝")


def list_tasks():
    task_dir = "02-task-management"
    if os.path.exists(task_dir):
        print(f"\n--- Contents of {task_dir} ---")
        subprocess.run(["ls", "-F", task_dir])
    else:
        print(f"\n[WARN] {task_dir} not found.")
    input("\n[PRESS ENTER TO CONTINUE]")


def menu():
    while True:
        clear_screen()
        print_header()
        print("\n1. Explore Task Management Project")
        print("2. View Project Summary")
        print("0. Back to Main Menu")

        choice = input("\nEnter choice: ")

        if choice == "1":
            list_tasks()
        elif choice == "2":
            if os.path.exists("PROJECT_SUMMARY.md"):
                with open("PROJECT_SUMMARY.md", "r") as f:
                    print(f.read())
            input("\n[PRESS ENTER TO CONTINUE]")
        elif choice == "0":
            sys.exit(0)


if __name__ == "__main__":
    menu()
