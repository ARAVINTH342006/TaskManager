from flask import Flask, request, jsonify
import joblib
import mysql.connector
import pandas as pd
from datetime import datetime

app = Flask(__name__)
model = joblib.load('model.joblib')  

def fetch_user_stats(user_id):
    cnx = mysql.connector.connect(host="localhost", user="root", password="aravinth2006", database="task_manager")
    q = "SELECT COUNT(*) AS overdue_count FROM tasks WHERE user_id=%s AND status='Overdue'"
    df = pd.read_sql(q, cnx, params=(user_id,))
    cnx.close()
    return int(df['overdue_count'].iloc[0]) if not df.empty else 0

@app.route('/predict', methods=['POST'])
def predict():
    data = request.json
    
    user_id = int(data['user_id'])
    created_at = pd.to_datetime(data.get('created_at', datetime.now().date()))
    deadline = pd.to_datetime(data.get('deadline', created_at.date()))
    category = data.get('category', 'study')

    days_left = (deadline.date() - created_at.date()).days
    
    overdue_count = fetch_user_stats(user_id)
    past_overdue_ratio = 1.0 if overdue_count >= 3 else (0.5 if overdue_count == 2 else 0.0)

    df = pd.DataFrame([{
        'days_left': days_left,
        'category': category,
        'past_overdue_ratio': past_overdue_ratio
    }])
    
    pred = model.predict(df)[0]      
    prob = model.predict_proba(df)[0,1] if hasattr(model, 'predict_proba') else None

    break_suggestion = None
    if data.get('session_minutes', 0) >= 50:
        break_suggestion = "Take a 5-min break"
    elif data.get('tasks_done_in_session', 0) >= 3:
        break_suggestion = "Take a short break"

    return jsonify({
        'delay_prediction': int(pred),
        'delay_probability': float(prob) if prob is not None else None,
        'break_suggestion': break_suggestion
    })

if __name__ == '__main__':
    app.run(port=5000)
