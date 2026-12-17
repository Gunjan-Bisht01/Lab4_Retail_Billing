import sqlite3

# Connect to the database
connection = sqlite3.connect("retail_billing.db")

# Read SQL commands from database.sql
with open("database.sql", "r") as file:
    sql_commands = file.read()

# Execute all SQL commands
connection.executescript(sql_commands)

# Save and close
connection.commit()
connection.close()

print("Database created successfully!")
print("All tables and products added.")