<?php
class MasterData
{
    private const ENTITIES = [
        'category' => [
            'table' => 'categories',
            'search' => ['category_name', 'description'],
        ],
        'institution' => [
            'table' => 'institutions',
            'search' => ['institution_name', 'government_level'],
        ],
        'region' => [
            'table' => 'regions',
            'search' => ['village', 'district', 'city', 'province'],
        ],
    ];

    public function __construct(private PDO $db) {}

    public static function isValidEntity(string $entity): bool
    {
        return isset(self::ENTITIES[$entity]);
    }

    public static function validationRules(string $entity): array
    {
        return match ($entity) {
            'category' => [
                'category_name' => 'required|min:2|max:100',
                'description' => 'max:500',
            ],
            'institution' => [
                'institution_name' => 'required|min:2|max:150',
                'government_level' => 'max:100',
                'region_id' => 'int',
            ],
            'region' => [
                'village' => 'required|min:1|max:100',
                'district' => 'required|min:1|max:100',
                'city' => 'required|min:1|max:100',
                'province' => 'required|min:1|max:100',
            ],
            default => [],
        };
    }

    public function listItems(string $entity, string $search, int $page, int $perPage): array
    {
        $definition = self::ENTITIES[$entity];
        $table = $definition['table'];
        $where = '';
        $params = [];

        if ($search !== '') {
            $terms = [];
            foreach ($definition['search'] as $column) {
                $terms[] = "$column LIKE ?";
                $params[] = '%' . $search . '%';
            }
            $where = ' WHERE ' . implode(' OR ', $terms);
        }

        $count = $this->db->prepare("SELECT COUNT(*) FROM $table$where");
        $count->execute($params);
        $total = (int)$count->fetchColumn();

        if ($entity === 'institution') {
            $columns = 'i.id, i.institution_name, i.government_level, i.region_id,
                        r.village, r.district, r.city, r.province';
            $from = 'institutions i LEFT JOIN regions r ON r.id = i.region_id';
            if ($where !== '') {
                $where = str_replace(
                    ['institution_name', 'government_level'],
                    ['i.institution_name', 'i.government_level'],
                    $where
                );
            }
        } elseif ($entity === 'category') {
            $columns = 'id, category_name, description';
            $from = 'categories';
        } else {
            $columns = 'id, village, district, city, province';
            $from = 'regions';
        }

        $statement = $this->db->prepare(
            "SELECT $columns FROM $from$where ORDER BY "
            . ($entity === 'category' ? 'category_name' :
                ($entity === 'institution' ? 'i.institution_name' : 'province, city, district, village'))
            . ' LIMIT ? OFFSET ?'
        );
        foreach ($params as $index => $value) {
            $statement->bindValue($index + 1, $value, PDO::PARAM_STR);
        }
        $statement->bindValue(count($params) + 1, $perPage, PDO::PARAM_INT);
        $statement->bindValue(count($params) + 2, ($page - 1) * $perPage, PDO::PARAM_INT);
        $statement->execute();

        return [
            'items' => $statement->fetchAll(),
            'pagination' => [
                'page' => $page,
                'per_page' => $perPage,
                'total' => $total,
                'total_pages' => max(1, (int)ceil($total / $perPage)),
            ],
        ];
    }

    public function find(string $entity, int $id): ?array
    {
        $table = self::ENTITIES[$entity]['table'];
        $statement = $this->db->prepare("SELECT * FROM $table WHERE id = ?");
        $statement->execute([$id]);
        return $statement->fetch() ?: null;
    }

    public function create(string $entity, array $data): int
    {
        $values = $this->values($entity, $data);
        $columns = array_keys($values);
        $placeholders = implode(', ', array_fill(0, count($columns), '?'));
        $statement = $this->db->prepare(
            'INSERT INTO ' . self::ENTITIES[$entity]['table']
            . ' (' . implode(', ', $columns) . ') VALUES (' . $placeholders . ')'
        );
        $statement->execute(array_values($values));
        return (int)$this->db->lastInsertId();
    }

    public function update(string $entity, int $id, array $data): void
    {
        $values = $this->values($entity, $data);
        $assignments = implode(
            ', ',
            array_map(static fn(string $column): string => "$column = ?", array_keys($values))
        );
        $statement = $this->db->prepare(
            'UPDATE ' . self::ENTITIES[$entity]['table']
            . " SET $assignments WHERE id = ?"
        );
        $statement->execute([...array_values($values), $id]);
    }

    public function delete(string $entity, int $id): string
    {
        return run_transaction(function () use ($entity, $id): string {
            $table = self::ENTITIES[$entity]['table'];
            $statement = $this->db->prepare(
                "SELECT id FROM $table WHERE id = ? FOR UPDATE"
            );
            $statement->execute([$id]);
            if (!$statement->fetchColumn()) {
                return 'not_found';
            }

            $references = match ($entity) {
                'category' => [['complaints', 'category_id']],
                'institution' => [
                    ['complaints', 'institution_id'],
                    ['users', 'institution_id'],
                ],
                'region' => [['institutions', 'region_id']],
            };
            foreach ($references as [$referenceTable, $column]) {
                $check = $this->db->prepare(
                    "SELECT 1 FROM $referenceTable WHERE $column = ? LIMIT 1"
                );
                $check->execute([$id]);
                if ($check->fetchColumn()) {
                    return 'referenced';
                }
            }

            $delete = $this->db->prepare("DELETE FROM $table WHERE id = ?");
            $delete->execute([$id]);
            return 'deleted';
        });
    }

    private function values(string $entity, array $data): array
    {
        return match ($entity) {
            'category' => [
                'category_name' => trim($data['category_name']),
                'description' => trim($data['description'] ?? ''),
            ],
            'institution' => [
                'institution_name' => trim($data['institution_name']),
                'government_level' => trim($data['government_level'] ?? ''),
                'region_id' => ($data['region_id'] ?? '') === ''
                    ? null : (int)$data['region_id'],
            ],
            'region' => [
                'village' => trim($data['village']),
                'district' => trim($data['district']),
                'city' => trim($data['city']),
                'province' => trim($data['province']),
            ],
        };
    }
}
