import mysql.connector
import json
import os
from datetime import datetime
from dotenv import load_dotenv

load_dotenv()

def generate_daily_report():

    print("Iniciando script de automatización y analítica en Python...")

    try:
        connection = mysql.connector.connect(
            host=os.getenv("DB_HOST", "localhost"),
            user=os.getenv("DB_USER", "root"),
            password=os.getenv("DB_PASSWORD", ""),
            database=os.getenv("DB_NAME", "urban_ride_logistics"),
            port=int(os.getenv("DB_PORT", 3306))
        )
        
        cursor = connection.cursor(dictionary=True)

        query = """
            SELECT r.name as role_name, COUNT(u.id) as total_users
            FROM roles r
            LEFT JOIN users u ON r.id = u.role_id
            GROUP BY r.name;
        """
        cursor.execute(query)
        user_metrics = cursor.fetchall()

        report_data = {
            "report_id": f"REP-{datetime.now().strftime('%Y%m%d%H%M%S')}",
            "generated_at": datetime.now().isoformat(),
            "platform_metrics": {
                "users_by_role": {row['role_name']: row['total_users'] for row in user_metrics}
            },
            "system_status": "OPTIMAL"
        }

        output_filename = "daily_performance_report.json"
        with open(output_filename, "w", encoding="utf-8") as json_file:
            json.dump(report_data, json_file, indent=4, ensure_ascii=False)

        print(f"Reporte generado exitosamente: '{output_filename}'")

    except mysql.connector.Error as error:
        print(f"❌ Error al interactuar con MySQL desde Python: {error}")

    finally:

        if 'connection' in locals() and connection.is_connected():
            cursor.close()
            connection.close()
            print("Conexión a MySQL cerrada por Python.")

if __name__ == "__main__":
    generate_daily_report()            