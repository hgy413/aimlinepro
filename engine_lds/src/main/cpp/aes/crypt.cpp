#include "crypt.h"


crypt::crypt(uint8_t *aeskey, int nsize) {
	memset(&ctx.key, 0, sizeof(ctx.key));
	memcpy(&ctx.key, aeskey, m(nsize, sizeof(ctx.key)));

	aes256_init(&ctx, ctx.key);
}

crypt::~crypt() {

}

int crypt::m(int a, int b) {
	return a > b ? b : a;
}

const char _hex[] = {'0','1','2','3','4','5','6','7','8','9','A','B','C','D','E','F'};
std::string strToHex(unsigned char *str, int len) {
	std::string strRet;
	for (int i = 0; i < len; i++) {
		strRet += _hex[str[i] >> 4];
		strRet += _hex[str[i] & 0x0F];
	}
	return strRet;
}

unsigned int hex2int(char c) {
	if (c >= '0' && c <= '9') {
		return (unsigned int) (c - 48);
	} else if (c >= 'A' && c <= 'F') {
		return (unsigned int) (c - 55);
	} else if (c >= 'a' && c <= 'f') {
		return (unsigned int) (c - 87);
	} else {
		return 0;
	}
}

unsigned char* hexToStr(unsigned char *hex, int len) {
	unsigned char* strRet = new unsigned char[len/2 + 1];
	int k = 0;
	for (int i = 0; i < len;) {
		unsigned int a = hex2int(hex[i++]);
		unsigned int b = hex2int(hex[i++]);
		strRet[k++] = (unsigned char)(a * 16 + b);
	}
	strRet[k] = '\0';
	return strRet;
}

std::string crypt::encrypt(uint8_t *pdata, size_t nlen) {
	uint8_t *buf;

	size_t nleast = nlen;
	if (nlen % 16 != 0) {
		nleast = 16 * (nlen / 16 + 1);
	}

	buf = (uint8_t *)malloc(nleast + 1); // 多留一位0
	memset(buf + nlen, 0, nleast - nlen);
	memcpy(buf, pdata, nlen);

	for (unsigned long i = 0; i < nleast / 16; i++) {
		uint8_t *buff = buf + (i * 16);
		aes256_encrypt_ecb(&ctx, buff);
	}

	aes256_done(&ctx);

	nlen = nleast;

	std::string strRet = strToHex(buf, nlen);
	free(buf);
	return strRet;
}



std::string crypt::decrypt(uint8_t *pHexdata, size_t nlen) {
	unsigned char* pData = hexToStr(pHexdata, nlen);
	nlen = nlen / 2;
	size_t nleast = nlen;
	if (nlen % 16 != 0) {
		return NULL;
	}

	for (unsigned long i = 0; i < nleast / 16; i++) {
		uint8_t *buff = pData + (i * 16);
		aes256_decrypt_ecb(&ctx, buff);
	}

	aes256_done(&ctx);
	std::string strRet((char *)pData);
	return strRet;
}