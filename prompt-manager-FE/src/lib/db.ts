import dotenv from "dotenv";
import pkg from "pg";

dotenv.config();
const { Pool } = pkg;

console.log("DATABASE_URL:", process.env.DATABASE_URL); // 👀 debug

const isProduction = process.env.NODE_ENV === "production";

export const pool = new Pool({
  connectionString: process.env.DATABASE_URL,
  ssl: isProduction ? { rejectUnauthorized: false } : false,
});

// Test connection
pool.query("SELECT NOW()", (err: { stack: any; }, res: { rows: { now: any; }[]; }) => {
  if (err) {
    console.error("Connection error", err.stack);
  } else {
    console.log("Connected to DB at", res.rows[0].now);
  }
});
