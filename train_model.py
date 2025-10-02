import mysql.connector
import pandas as pd
from datetime import datetime
from sklearn.model_selection import train_test_split
from sklearn.linear_model import LogisticRegression
from sklearn.preprocessing import OneHotEncoder
from sklearn.compose import ColumnTransformer
from sklearn.pipeline import Pipeline
import joblib

cnx = mysql.connector.connect(
    host="localhost", user="root", password="aravinth2006", database="task_manager")

query = """SELECT t.id, t.user_id, t.title, t.category, t.created_at, t.deadline, t.completed_at
FROM tasks t WHERE t.created_at IS NOT NULL"""
df = pd.read_sql(query, cnx, parse_dates=['created_at','deadline','completed_at'])
cnx.close()

def compute_days_left(row):
    if pd.isna(row['deadline']) or pd.isna(row['created_at']):
        return 0
    return (row['deadline'].date() - row['created_at'].date()).days

df['days_left'] = df.apply(compute_days_left, axis=1)
# label: delayed?
def label_delayed(row):
    if pd.isna(row['completed_at']):
        # if not completed but deadline already passed -> delayed
        return int(pd.notna(row['deadline']) and (row['deadline'].date() < datetime.now().date()))
    return int(row['completed_at'].date() > row['deadline'].date())
df['delayed'] = df.apply(label_delayed, axis=1)

# Simple per-user historical feature (past overdue ratio)
past = df.groupby('user_id').apply(lambda g: pd.Series({
    'overdue_count': ((g['completed_at'].notna()) & (g['completed_at'] > g['deadline'])).sum(),
    'total_done': g['completed_at'].notna().sum()
})).reset_index()
past['past_overdue_ratio'] = past.apply(lambda r: (r['overdue_count']/r['total_done']) if r['total_done']>0 else 0, axis=1)
df = df.merge(past[['user_id','past_overdue_ratio']], on='user_id', how='left')
df['past_overdue_ratio'].fillna(0, inplace=True)

# Keep features and label
X = df[['days_left','category','past_overdue_ratio']]
y = df['delayed']

# Preprocessing: one-hot category
preprocessor = ColumnTransformer(
    transformers=[('cat', OneHotEncoder(handle_unknown='ignore'), ['category'])],
    remainder='passthrough')

pipeline = Pipeline([
    ('prep', preprocessor),
    ('clf', LogisticRegression(max_iter=500))
])

# train/test split for sanity check
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
pipeline.fit(X_train, y_train)
print("Train score:", pipeline.score(X_train, y_train))
print("Test score:", pipeline.score(X_test, y_test))

# save model
joblib.dump(pipeline, 'model.joblib')
print("Saved model to model.joblib")
