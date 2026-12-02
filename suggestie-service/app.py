"""Wat spelen we vanavond? Een kleine API die spellen voorstelt uit de GameNight Hub-databank."""
import os
import random

import pymysql
from flask import Flask, jsonify, request

app = Flask(__name__)


def verbind():
    # standaard: MySQL op je eigen computer (poort 3307); in Docker Compose: DB_HOST=db, DB_PORT=3306
    return pymysql.connect(
        host=os.environ.get("DB_HOST", "localhost"),
        port=int(os.environ.get("DB_PORT", "3307")),
        user=os.environ.get("DB_USER", "root"),
        password=os.environ["DB_PASSWORD"],   # geheim: geen standaardwaarde
        database=os.environ.get("DB_NAME", "gamenighthub"),
        cursorclass=pymysql.cursors.DictCursor,
    )


def geschikte_spellen(spelers, minuten):
    sql = ("SELECT titel, min_spelers, max_spelers, speelduur FROM spel "
           "WHERE min_spelers <= %s AND max_spelers >= %s AND speelduur <= %s "
           "ORDER BY speelduur DESC, titel")
    with verbind() as conn:
        with conn.cursor() as cur:
            cur.execute(sql, (spelers, spelers, minuten))
            return cur.fetchall()


def lees_getal(naam, standaard):
    waarde = request.args.get(naam, standaard)
    try:
        getal = int(waarde)
    except (TypeError, ValueError):
        return None
    return getal if getal > 0 else None


@app.get("/health")
def health():
    return jsonify(status="ok")


@app.get("/suggesties")
def suggesties():
    spelers = lees_getal("spelers", None)
    minuten = lees_getal("minuten", 600)
    if spelers is None or minuten is None:
        return jsonify(fout="geef 'spelers' (en optioneel 'minuten') als positief geheel getal"), 400
    spellen = geschikte_spellen(spelers, minuten)
    return jsonify(spelers=spelers, minuten=minuten, aantal=len(spellen), suggesties=spellen)


@app.get("/verras-me")
def verras_me():
    spelers = lees_getal("spelers", None)
    minuten = lees_getal("minuten", 600)
    if spelers is None or minuten is None:
        return jsonify(fout="geef 'spelers' (en optioneel 'minuten') als positief geheel getal"), 400
    spellen = geschikte_spellen(spelers, minuten)
    if not spellen:
        return jsonify(fout="geen spel gevonden voor deze avond"), 404
    keuze = random.choice(spellen)
    return jsonify(keuze=keuze["titel"], waarom=f"{keuze['titel']} speel je met {spelers} in ongeveer {keuze['speelduur']} minuten")


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
