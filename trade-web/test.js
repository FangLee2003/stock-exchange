function congVaoPhanThapPhan(soBanDau, soCongThem) {
    const spl = soBanDau.toString().split(".")[1].length;
    var ketQua = soBanDau + soCongThem*(1/Math.pow(10,spl));
    return ketQua.toFixed(spl);
}

