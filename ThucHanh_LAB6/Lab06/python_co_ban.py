# 1. Biáº¿n vÃ  chuá»—i
ten_bai = "Lab 6"
cong = 8080
print("Ten bai:", ten_bai)
print(f"Cong web: {cong}")

# 2. Äiá»u kiá»‡n if / elif / else
duong_dan = "/admin"
if duong_dan == "/":
    print("Day la trang chu")
elif duong_dan == "/admin":
    print("Day la trang quan tri")
else:
    print("Khong tim thay trang")

# 3. VÃ²ng láº·p for
for so_cong in [80, 443, 8080]:
    print("Kiem tra cong", so_cong)

# 4. HÃ m (def) vÃ  giÃ¡ trá»‹ tráº£ vá» (return)
def chao(ten):
    return "Xin chao " + ten

print(chao("sinh vien"))

# 5. Tá»« Ä‘iá»ƒn (dict): tra cá»©u theo khÃ³a
trang = {"/": "index.html", "/admin": "admin.html"}
print(trang.get("/admin"))
print(trang.get("/abc"))

# 6. Báº¯t lá»—i try / except
try:
    so = int("abc")
except ValueError:
    print("Loi: 'abc' khong phai la so")
