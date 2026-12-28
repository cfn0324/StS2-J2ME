import struct
import unittest
from decode_ctex import decode_one, _BC_DECODE

class TextureTests(unittest.TestCase):
    def test_godot_format_ids(self):
        self.assertEqual(_BC_DECODE[22], 'bc7')
        self.assertEqual(_BC_DECODE[24], 'bc6')
        self.assertNotIn(23, _BC_DECODE)  # signed HDR is not supported by this binding

    def test_bgra_and_partial_blocks(self):
        header=bytearray(52)
        header[:4]=b'GST2'
        struct.pack_into('<II',header,8,3,3)
        struct.pack_into('<HH',header,40,3,3)
        struct.pack_into('<I',header,48,17)
        block=struct.pack('<HHI',0xf800,0,0)
        image=decode_one(bytes(header)+block)
        self.assertEqual(image.size,(3,3))
        self.assertEqual(image.getpixel((1,1)),(255,0,0,255))
        with self.assertRaises(ValueError):decode_one(bytes(header)+block[:2])

if __name__=='__main__':unittest.main()
