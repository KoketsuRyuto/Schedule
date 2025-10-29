package com.hubell.schedule.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ユーザマスタテーブル
 */
@AllArgsConstructor
@Data
@NoArgsConstructor
@Table(name="m_users", schema="dbo")
public class MasterUsers implements Serializable {
	// ID
	@Id
	private Integer id;
	// 社員番号
	private String number;
	// 名称（姓）
	@Column(value="last_name")
	private String lastName;
	// 名称（名）
	@Column(value="first_name")
	private String firstName;
	// メールアドレス
	private String email;
	// パスワード
	private String password;
	// ソルトキー
	@Column(value="salt_key")
	private String saltKey;
	// 社員種別
	@Column(value="staff_type")
	private String staffType;
	// 表示種別
	@Column(value="show_type")
	private String showType;
	// 登録者
	@Column(value="created_by")
	@InsertOnlyProperty
	private int createdBy;
	// 登録日時
	@Column(value="created_at")
	@InsertOnlyProperty
	private LocalDateTime createdAt;
	// 更新者
	@Column(value="updated_by")
	private int updatedBy;
	// 更新日時
	@Column(value="updated_at")
	private LocalDateTime updatedAt;
	
	@Transient
	private String color;

	/**
	 * 暗号化
	 * @param text 平文パスワード
	 * @return 暗号化
	 */
	public String encrypt(String text) {
	    TextEncryptor encryptor = Encryptors.delux("Hubell#7650&SaltKey", this.saltKey);
		return encryptor.encrypt(text);
	}
	
	/**
     * 暗号化されたパスワードを復号化する
     * @param encryptedText 暗号化されたテキスト
     * @return 復号化されたパスワード
     */
    public String decrypt(String text) {
        TextEncryptor decryptor = Encryptors.delux("Hubell#7650&SaltKey", this.saltKey);
        return decryptor.decrypt(text);
	}

	/**
	 * ソルトキー生成
	 * @return
	 */
	public String getSaltValue() {
		byte[] bytes = KeyGenerators.secureRandom(16).generateKey();
		return new String(Hex.encode(bytes));
	}

	/**
	 * 一致
	 * @param text 平文パスワード
	 * @return
	 */
	public boolean isMatch(String text) {
		String decryptedPassword = this.decrypt(this.password); // 保存されている暗号化パスワードを復号化
        return text.equals(decryptedPassword);
	}
}