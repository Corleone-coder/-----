import os
import re
import sqlite3
import tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DB_HELPER = os.path.join(ROOT, "app", "src", "main", "java",
                         "com", "example", "contacts", "database", "DBHelper.java")


def load_create_sql():
    src = open(DB_HELPER, encoding="utf-8").read()
    tail = src.split("CREATE_TABLE_SQL =", 1)[1]
    expr = re.sub(r"\s*\n\s*", " ", tail[:tail.index('");"') + len('");"')]).strip()
    for const, value in {
        "TABLE_CONTACTS": "contacts", "COLUMN_ID": "id",
        "COLUMN_NAME": "name", "COLUMN_PHONE": "phone",
        "COLUMN_EMAIL": "email", "COLUMN_HOBBIES": "hobbies",
    }.items():
        expr = expr.replace(const, '"' + value + '"')
    return eval(expr)


SQL_CREATE = load_create_sql()
SQL_INSERT = "INSERT INTO contacts (name, phone, email, hobbies) VALUES (?, ?, ?, ?)"
SQL_QUERY = "SELECT * FROM contacts ORDER BY id DESC"
SQL_DELETE = "DELETE FROM contacts WHERE id = ?"

results = []


def check(code, title, cond, detail=""):
    status = "PASS" if cond else "FAIL"
    results.append((code, title, status, detail))
    print(f"[{status}] {code} {title}" + (f" -> {detail}" if detail else ""))


db_file = os.path.join(tempfile.gettempdir(), "simplecontacts_verify.db")
if os.path.exists(db_file):
    os.remove(db_file)

# 1. 首次运行建库建表
conn = sqlite3.connect(db_file)
conn.execute(SQL_CREATE)
tables = [r[0] for r in conn.execute(
    "SELECT name FROM sqlite_master WHERE type='table'")]
check("DB-1", "首次运行创建 contacts 数据表", "contacts" in tables, str(tables))

# 2. 表结构符合设计
cols = {r[1]: (r[2], r[3], r[5]) for r in conn.execute("PRAGMA table_info(contacts)")}
expected = {"id", "name", "phone", "email", "hobbies"}
check("DB-2", "字段与约束与设计方案一致",
      set(cols.keys()) == expected
      and cols["id"][0] == "INTEGER" and cols["id"][2] == 1
      and cols["name"][0] == "TEXT" and cols["name"][1] == 1
      and cols["phone"][0] == "TEXT" and cols["phone"][1] == 1
      and cols["email"][1] == 0 and cols["hobbies"][1] == 0,
      str(cols))

# 3. 新增联系人（含中文与爱好、选填留空）
ids = []
for row in [
    ("张三", "13800138000", "zhangsan@example.com", "篮球、阅读"),
    ("李四", "13900139000", "", "音乐"),
    ("张三", "13700137000", None, None),
]:
    cur = conn.execute(SQL_INSERT, row)
    ids.append(cur.lastrowid)
conn.commit()
count = conn.execute("SELECT COUNT(*) FROM contacts").fetchone()[0]
check("TC01/TC02/TC10", "中文信息、爱好与空选填正确写入",
      count == 3 and ids == [1, 2, 3], f"count={count}, ids={ids}")

# 4. 查询全部并按 id DESC 排序
rows = conn.execute(SQL_QUERY).fetchall()
check("TC05/DB-4", "查询全部且按 id DESC 排序",
      [r[0] for r in rows] == [3, 2, 1] and rows[0][1] == "张三",
      str([(r[0], r[1], r[4]) for r in rows]))

# 5. NOT NULL 约束拒绝空姓名/电话
rejected = 0
for row in [(None, "13800000000", "", ""), ("王五", None, "", "")]:
    try:
        conn.execute(SQL_INSERT, row)
    except sqlite3.IntegrityError:
        rejected += 1
conn.rollback()
check("TC03/TC04", "数据库层拒绝 name/phone 为 NULL", rejected == 2,
      f"rejected={rejected}")

# 6. 删除指定 ID 只影响一条记录
cur = conn.execute(SQL_DELETE, (str(ids[1]),))
conn.commit()
remaining = [r[0] for r in conn.execute(SQL_QUERY)]
check("TC06/DB-5", "按唯一 ID 删除且只影响目标记录",
      cur.rowcount == 1 and remaining == [3, 1], str(remaining))

# 7. 删除不存在的 ID
cur = conn.execute(SQL_DELETE, ("9999",))
conn.commit()
check("ET03", "删除不存在联系人返回 0 行", cur.rowcount == 0,
      f"rowcount={cur.rowcount}")

# 8. 关闭并重新打开数据库，历史数据持久化
conn.close()
conn = sqlite3.connect(db_file)
rows = conn.execute(SQL_QUERY).fetchall()
check("TC09/DB-6", "关闭重启后历史数据仍然存在",
      len(rows) == 2 and [r[0] for r in rows] == [3, 1], str([(r[0], r[1]) for r in rows]))

# 9. 允许同名不同联系人
names = [r[1] for r in rows]
check("业务规则7", "允许存在姓名相同的不同联系人",
      names.count("张三") == 2, str(names))

conn.close()
os.remove(db_file)

passed = sum(1 for r in results if r[2] == "PASS")
print(f"\nTOTAL: {passed}/{len(results)} passed")
if passed != len(results):
    raise SystemExit(1)
