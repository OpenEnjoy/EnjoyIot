"""在 _sql/tools 目录运行 python -m unittest test_convertor。"""

import unittest

from convertor import Convertor, DDLParser


class IndexTest(unittest.TestCase):
    def test_parser_keeps_composite_index_order(self):
        ddl = DDLParser(
            "CREATE TABLE reading (uid BIGINT, ts INT, INDEX ix (uid ASC, ts DESC));"
        ).run()[0]
        self.assertEqual(
            list(Convertor.index(ddl)),
            ["CREATE INDEX idx_reading_01 ON reading (uid, ts desc)"],
        )

    def test_legacy_nested_columns(self):
        index = {
            "columns": [
                [{"name": "UID", "order": "ASC"}, {"name": "TS", "order": "DESC"}]
            ]
        }
        ddl = {"table_name": "Reading", "index": [index]}
        self.assertEqual(
            list(Convertor.index(ddl)),
            ["CREATE INDEX idx_reading_01 ON reading (uid, ts desc)"],
        )

    def test_flat_names_are_not_split_into_characters(self):
        ddl = {
            "table_name": "Reading",
            "index": [
                {"columns": ["UID"], "detailed_columns": []},
                {"columns": ["TS", "DeviceID"]},
            ],
        }
        self.assertEqual(
            list(Convertor.index(ddl)),
            [
                "CREATE INDEX idx_reading_01 ON reading (uid)",
                "CREATE INDEX idx_reading_02 ON reading (ts, deviceid)",
            ],
        )

    def test_table_without_indexes(self):
        self.assertEqual(list(Convertor.index({"index": []})), [])


if __name__ == "__main__":
    unittest.main()
